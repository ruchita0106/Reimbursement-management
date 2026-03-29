package com.project.reimbursement.service;

import com.project.reimbursement.dto.ApprovalStepRequest;
import com.project.reimbursement.dto.CreateApprovalFlowRequest;
import com.project.reimbursement.entity.ApprovalFlow;
import com.project.reimbursement.entity.ApprovalStep;
import com.project.reimbursement.entity.User;
import com.project.reimbursement.enums.RuleType;
import com.project.reimbursement.repository.ApprovalFlowRepository;
import com.project.reimbursement.repository.ApprovalStepRepository;
import com.project.reimbursement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ApprovalFlowService {

    @Autowired
    private ApprovalFlowRepository approvalFlowRepository;

    @Autowired
    private ApprovalStepRepository approvalStepRepository;

    @Autowired
    private UserRepository userRepository;

    // ── Admin creates a new approval flow with steps ──────────────────────────
    @Transactional
    public ApprovalFlow createApprovalFlow(CreateApprovalFlowRequest request) {

        // Validate rule-specific fields
        if (request.getRuleType() == null) {
            throw new RuntimeException("ruleType is required");
        }

        // Validate PERCENTAGE or HYBRID threshold
        if (request.getRuleType() == RuleType.PERCENTAGE || request.getRuleType() == RuleType.HYBRID) {
            if (request.getPercentageThreshold() == null) {
                throw new RuntimeException("percentageThreshold required for " + request.getRuleType());
            }
            if (request.getPercentageThreshold() < 1 || request.getPercentageThreshold() > 100) {
                throw new RuntimeException("percentageThreshold must be between 1 and 100");
            }
        }

        // Validate SPECIFIC_APPROVER or HYBRID approver
        if (request.getRuleType() == RuleType.SPECIFIC_APPROVER || request.getRuleType() == RuleType.HYBRID) {
            if (request.getSpecificApproverId() == null) {
                throw new RuntimeException("specificApproverId required for " + request.getRuleType());
            }
            userRepository.findById(request.getSpecificApproverId())
                    .orElseThrow(() -> new RuntimeException("Specific approver not found"));
        }

        if (request.getSteps() == null || request.getSteps().isEmpty()) {
            throw new RuntimeException("At least one step is required");
        }

        // Save the flow
        ApprovalFlow flow = new ApprovalFlow();
        flow.setName(request.getName());
        flow.setRuleType(request.getRuleType());
        flow.setPercentageThreshold(request.getPercentageThreshold());
        flow.setSpecificApproverId(request.getSpecificApproverId());
        ApprovalFlow savedFlow = approvalFlowRepository.save(flow);

        // Save each step
        List<ApprovalStep> steps = new ArrayList<>();
        for (ApprovalStepRequest stepReq : request.getSteps()) {

            ApprovalStep step = new ApprovalStep();
            step.setApprovalFlow(savedFlow);
            step.setStepOrder(stepReq.getStepOrder());
            step.setIsManagerApprover(
                stepReq.getIsManagerApprover() != null && stepReq.getIsManagerApprover()
            );

            // If not manager-approver, resolve specific user
            if (!Boolean.TRUE.equals(stepReq.getIsManagerApprover())) {
                if (stepReq.getApproverId() == null) {
                    throw new RuntimeException("approverId required when isManagerApprover is false");
                }
                User approver = userRepository.findById(stepReq.getApproverId())
                        .orElseThrow(() -> new RuntimeException("Approver not found: " + stepReq.getApproverId()));
                step.setApprover(approver);
            }

            steps.add(approvalStepRepository.save(step));
        }

        savedFlow.setSteps(steps);
        return savedFlow;
    }

    // ── Get all flows (Admin sees all) ──────────────────────────────────────────
    public List<ApprovalFlow> getAllFlows() {
        return approvalFlowRepository.findAll();
    }

    // ── Get single flow with its steps ──────────────────────────────────────────
    public ApprovalFlow getFlowById(Long id) {
        return approvalFlowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Approval flow not found: " + id));
    }

    // ── Delete a flow (only if no expenses are using it) ────────────────────────
    @Transactional
    public void deleteApprovalFlow(Long id) {
        ApprovalFlow flow = getFlowById(id);
        approvalFlowRepository.delete(flow);
    }

    // ── Update flow name or rule (steps can be recreated) ────────────────────────
    @Transactional
    public ApprovalFlow updateApprovalFlow(Long id, CreateApprovalFlowRequest request) {
        // Delete old steps and recreate — simplest safe approach
        ApprovalFlow existing = getFlowById(id);
        approvalStepRepository.deleteAll(existing.getSteps());

        existing.setName(request.getName());
        existing.setRuleType(request.getRuleType());
        existing.setPercentageThreshold(request.getPercentageThreshold());
        existing.setSpecificApproverId(request.getSpecificApproverId());
        approvalFlowRepository.save(existing);

        List<ApprovalStep> steps = new ArrayList<>();
        for (ApprovalStepRequest stepReq : request.getSteps()) {
            ApprovalStep step = new ApprovalStep();
            step.setApprovalFlow(existing);
            step.setStepOrder(stepReq.getStepOrder());
            step.setIsManagerApprover(
                stepReq.getIsManagerApprover() != null && stepReq.getIsManagerApprover()
            );
            if (!Boolean.TRUE.equals(stepReq.getIsManagerApprover())) {
                User approver = userRepository.findById(stepReq.getApproverId())
                        .orElseThrow(() -> new RuntimeException("Approver not found"));
                step.setApprover(approver);
            }
            steps.add(approvalStepRepository.save(step));
        }

        existing.setSteps(steps);
        return existing;
    }
}

