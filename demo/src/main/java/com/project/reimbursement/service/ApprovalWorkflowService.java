package com.project.reimbursement.service;

import com.project.reimbursement.dto.ApproveRejectRequest;
import com.project.reimbursement.entity.*;
import com.project.reimbursement.enums.ApprovalDecision;
import com.project.reimbursement.enums.ExpenseStatus;
import com.project.reimbursement.enums.RuleType;
import com.project.reimbursement.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApprovalWorkflowService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ExpenseApprovalRecordRepository approvalRecordRepository;

    @Autowired
    private ApprovalFlowRepository approvalFlowRepository;

    @Autowired
    private ApprovalStepRepository approvalStepRepository;

    @Autowired
    private UserRepository userRepository;

    // Get currently logged-in user
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ── Initialize approval records when expense is submitted ─────────────────
    public void initializeApprovalRecords(Expense expense, ApprovalFlow approvalFlow) {
        List<ApprovalStep> steps = approvalStepRepository
                .findByApprovalFlowOrderByStepOrder(approvalFlow);

        for (ApprovalStep step : steps) {
            ExpenseApprovalRecord record = new ExpenseApprovalRecord();
            record.setExpense(expense);
            record.setStep(step);
            record.setDecision(ApprovalDecision.PENDING);
            approvalRecordRepository.save(record);
        }

        // Set expense status to IN_REVIEW
        expense.setStatus(ExpenseStatus.IN_REVIEW);
        expenseRepository.save(expense);
    }

    // ── Get the current approver for an expense ──────────────────────────────
    private User resolveApprover(ApprovalStep step, Expense expense) {
        if (step.getIsManagerApprover() != null && step.getIsManagerApprover()) {
            // Use employee's assigned manager
            User employee = expense.getSubmittedBy();
            return employee.getManager();
        } else {
            // Use specific approver
            return step.getApprover();
        }
    }

    // ── Get pending approval for current user ────────────────────────────────
    public List<Expense> getPendingForCurrentUser() {
        User currentUser = getCurrentUser();
        List<Expense> pendingExpenses = expenseRepository.findByStatus(ExpenseStatus.IN_REVIEW);

        // Filter to only show expenses where current user is the approver at the first pending step
        return pendingExpenses.stream()
                .filter(expense -> isCurrentUserApprover(expense, currentUser))
                .toList();
    }

    // ── Check if current user is approver for this expense ──────────────────
    private boolean isCurrentUserApprover(Expense expense, User currentUser) {
        List<ExpenseApprovalRecord> records = approvalRecordRepository.findByExpense(expense);

        // Find the first PENDING record
        ExpenseApprovalRecord pendingRecord = records.stream()
                .filter(r -> r.getDecision() == ApprovalDecision.PENDING)
                .findFirst()
                .orElse(null);

        if (pendingRecord == null) return false;

        User approver = resolveApprover(pendingRecord.getStep(), expense);
        return approver != null && approver.getId().equals(currentUser.getId());
    }

    // ── Check if expense should be auto-approved based on rules ──────────────
    private boolean shouldAutoApprove(Expense expense, ApprovalFlow flow, List<ExpenseApprovalRecord> records) {
        if (flow.getRuleType() == null || flow.getRuleType() == RuleType.SEQUENTIAL) {
            return false; // SEQUENTIAL requires all steps
        }

        if (flow.getRuleType() == RuleType.PERCENTAGE) {
            return checkPercentageRule(records, flow.getPercentageThreshold());
        }

        if (flow.getRuleType() == RuleType.SPECIFIC_APPROVER) {
            return checkSpecificApproverRule(records, flow.getSpecificApproverId());
        }

        if (flow.getRuleType() == RuleType.HYBRID) {
            return checkHybridRule(records, flow.getPercentageThreshold(), flow.getSpecificApproverId());
        }

        return false;
    }

    // ── PERCENTAGE Rule: 60% of approvers must approve ──────────────────────
    private boolean checkPercentageRule(List<ExpenseApprovalRecord> records, Integer percentage) {
        if (percentage == null) percentage = 60;

        long approved = records.stream()
                .filter(r -> r.getDecision() == ApprovalDecision.APPROVED)
                .count();

        long total = records.size();
        double approvalRate = (approved * 100.0) / total;

        return approvalRate >= percentage;
    }

    // ── SPECIFIC_APPROVER Rule: CFO/specific user must approve ──────────────
    private boolean checkSpecificApproverRule(List<ExpenseApprovalRecord> records, Long specificApproverId) {
        if (specificApproverId == null) return false;

        return records.stream()
                .filter(r -> r.getDecision() == ApprovalDecision.APPROVED)
                .anyMatch(r -> r.getDecidedBy() != null && r.getDecidedBy().getId().equals(specificApproverId));
    }

    // ── HYBRID Rule: 60% OR CFO approves → auto-approve ────────────────────
    private boolean checkHybridRule(List<ExpenseApprovalRecord> records, Integer percentage, Long specificApproverId) {
        boolean percentageMet = checkPercentageRule(records, percentage);
        boolean cfoPassed = checkSpecificApproverRule(records, specificApproverId);

        return percentageMet || cfoPassed;
    }

    // ── Approve expense (move to next step or mark as APPROVED) ──────────────
    public Expense approveExpense(Long expenseId, ApproveRejectRequest request) {
        User currentUser = getCurrentUser();
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        List<ExpenseApprovalRecord> records = approvalRecordRepository.findByExpense(expense);

        // Find first PENDING record
        ExpenseApprovalRecord pendingRecord = records.stream()
                .filter(r -> r.getDecision() == ApprovalDecision.PENDING)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No pending approval found"));

        User approver = resolveApprover(pendingRecord.getStep(), expense);

        // Verify current user is the approver
        if (!approver.getId().equals(currentUser.getId())) {
            throw new RuntimeException("You are not authorized to approve this expense");
        }

        // Mark this step as approved
        pendingRecord.setDecision(ApprovalDecision.APPROVED);
        pendingRecord.setDecidedBy(currentUser);
        pendingRecord.setComments(request.getComments());
        pendingRecord.setDecidedAt(LocalDateTime.now());
        approvalRecordRepository.save(pendingRecord);

        // Get the approval flow to check rules
        ApprovalFlow flow = pendingRecord.getStep().getApprovalFlow();
        List<ExpenseApprovalRecord> allRecords = approvalRecordRepository.findByExpense(expense);

        // Check if auto-approve based on rules
        if (shouldAutoApprove(expense, flow, allRecords)) {
            // Auto-approve remaining steps
            allRecords.stream()
                    .filter(r -> r.getDecision() == ApprovalDecision.PENDING)
                    .forEach(r -> {
                        r.setDecision(ApprovalDecision.APPROVED);
                        r.setDecidedBy(currentUser);
                        r.setComments("Auto-approved via " + flow.getRuleType() + " rule");
                        r.setDecidedAt(LocalDateTime.now());
                        approvalRecordRepository.save(r);
                    });

            expense.setStatus(ExpenseStatus.APPROVED);
            expenseRepository.save(expense);
        } else {
            // Check if there are more pending steps
            long pendingCount = allRecords.stream()
                    .filter(r -> r.getDecision() == ApprovalDecision.PENDING)
                    .count();

            if (pendingCount == 0) {
                // All steps approved → mark expense as APPROVED
                expense.setStatus(ExpenseStatus.APPROVED);
                expenseRepository.save(expense);
            }
        }

        return expense;
    }

    // ── Reject expense (immediate rejection, no further steps) ───────────────
    public Expense rejectExpense(Long expenseId, ApproveRejectRequest request) {
        User currentUser = getCurrentUser();
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        List<ExpenseApprovalRecord> records = approvalRecordRepository.findByExpense(expense);

        // Find first PENDING record
        ExpenseApprovalRecord pendingRecord = records.stream()
                .filter(r -> r.getDecision() == ApprovalDecision.PENDING)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No pending approval found"));

        User approver = resolveApprover(pendingRecord.getStep(), expense);

        // Verify current user is the approver
        if (!approver.getId().equals(currentUser.getId())) {
            throw new RuntimeException("You are not authorized to reject this expense");
        }

        // Mark this step as rejected
        pendingRecord.setDecision(ApprovalDecision.REJECTED);
        pendingRecord.setDecidedBy(currentUser);
        pendingRecord.setComments(request.getComments());
        pendingRecord.setDecidedAt(LocalDateTime.now());
        approvalRecordRepository.save(pendingRecord);

        // Mark expense as REJECTED
        expense.setStatus(ExpenseStatus.REJECTED);
        expenseRepository.save(expense);

        return expense;
    }

    // ── Get approval history for an expense ──────────────────────────────────
    public List<ExpenseApprovalRecord> getApprovalHistory(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        return approvalRecordRepository.findByExpense(expense);
    }
}

