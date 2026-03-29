package com.project.reimbursement.service;

import com.project.reimbursement.dto.SubmitExpenseRequest;
import com.project.reimbursement.entity.Expense;
import com.project.reimbursement.entity.User;
import com.project.reimbursement.enums.ExpenseStatus;
import com.project.reimbursement.repository.ApprovalFlowRepository;
import com.project.reimbursement.repository.ExpenseRepository;
import com.project.reimbursement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CurrencyService currencyService;

    @Autowired
    private ApprovalWorkflowService approvalWorkflowService;

    @Autowired
    private ApprovalFlowRepository approvalFlowRepository;

    // Get currently logged-in user from JWT token
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ── EMPLOYEE: Submit a new expense ──────────────────────────────
    public Expense submitExpense(SubmitExpenseRequest request) {
        User currentUser = getCurrentUser();

        // Company default currency — hardcoded for now
        // Phase 5: replace with currentUser.getCompany().getCurrency()
        String companyCurrency = "INR";

        // Convert employee's currency to company's currency
        Double convertedAmount = currencyService.convert(
                request.getAmount(),
                request.getOriginalCurrency(),
                companyCurrency
        );

        Expense expense = new Expense();
        expense.setSubmittedBy(currentUser);
        expense.setAmount(request.getAmount());
        expense.setOriginalCurrency(request.getOriginalCurrency().toUpperCase());
        expense.setConvertedAmount(convertedAmount);
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setStatus(ExpenseStatus.PENDING);

        Expense savedExpense = expenseRepository.save(expense);

        // TODO: Assign approval flow and initialize records
        // This will be done when admin assigns a flow to the expense
        // For now, expense starts as PENDING

        return savedExpense;
    }

    // ── EMPLOYEE: View only their own expenses ───────────────────────
    public List<Expense> getMyExpenses() {
        User currentUser = getCurrentUser();
        return expenseRepository.findBySubmittedBy(currentUser);
    }

    // ── EMPLOYEE: View their expenses filtered by status ─────────────
    public List<Expense> getMyExpensesByStatus(ExpenseStatus status) {
        User currentUser = getCurrentUser();
        return expenseRepository.findBySubmittedByAndStatus(currentUser, status);
    }

    // ── ADMIN: View all expenses ─────────────────────────────────────
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    // ── ADMIN: Filter all expenses by status ─────────────────────────
    public List<Expense> getAllExpensesByStatus(ExpenseStatus status) {
        return expenseRepository.findByStatus(status);
    }

    // ── ADMIN/MANAGER: View single expense detail ────────────────────
    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found: " + id));
    }

    // ── MANAGER: View expenses of their team only ────────────────────
    public List<Expense> getTeamExpenses() {
        User manager = getCurrentUser();
        List<User> teamMembers = userRepository.findByManagerId(manager.getId());
        return expenseRepository.findBySubmittedByIn(teamMembers);
    }

    // ── MANAGER: View team expenses filtered by status ───────────────
    public List<Expense> getTeamExpensesByStatus(ExpenseStatus status) {
        User manager = getCurrentUser();
        List<User> teamMembers = userRepository.findByManagerId(manager.getId());
        return expenseRepository.findBySubmittedByInAndStatus(teamMembers, status);
    }

    // ── ADMIN: Dashboard summary counts ─────────────────────────────
    public Map<String, Long> getDashboardSummary() {
        return Map.of(
            "total",    expenseRepository.count(),
            "pending",  expenseRepository.countByStatus(ExpenseStatus.PENDING),
            "approved", expenseRepository.countByStatus(ExpenseStatus.APPROVED),
            "rejected", expenseRepository.countByStatus(ExpenseStatus.REJECTED)
        );
    }

    // ── EMPLOYEE: Dashboard summary for their own expenses ───────────
    public Map<String, Long> getMyExpenseSummary() {
        User currentUser = getCurrentUser();
        return Map.of(
            "total",    expenseRepository.countBySubmittedBy(currentUser),
            "pending",  expenseRepository.countBySubmittedByAndStatus(currentUser, ExpenseStatus.PENDING),
            "approved", expenseRepository.countBySubmittedByAndStatus(currentUser, ExpenseStatus.APPROVED),
            "rejected", expenseRepository.countBySubmittedByAndStatus(currentUser, ExpenseStatus.REJECTED)
        );
    }

    // ── ADMIN: Assign approval flow to expense and initialize records ───────
    public Expense assignApprovalFlow(Long expenseId, Long approvalFlowId) {
        Expense expense = getExpenseById(expenseId);
        var approvalFlow = approvalFlowRepository.findById(approvalFlowId)
                .orElseThrow(() -> new RuntimeException("Approval flow not found"));

        approvalWorkflowService.initializeApprovalRecords(expense, approvalFlow);
        return expenseRepository.findById(expenseId).orElse(expense);
    }

    // ── Save expense ─────────────────────────────────────────────────────────
    public Expense save(Expense expense) {
        return expenseRepository.save(expense);
    }
}
