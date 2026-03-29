package com.project.reimbursement.dto;

import com.project.reimbursement.enums.RuleType;
import lombok.Data;

import java.util.List;

@Data
public class CreateApprovalFlowRequest {
    private String name;
    private RuleType ruleType;         // SEQUENTIAL, PERCENTAGE, SPECIFIC_APPROVER, HYBRID
    private Integer percentageThreshold; // for PERCENTAGE and HYBRID
    private Long specificApproverId;    // for SPECIFIC_APPROVER and HYBRID
    private List<ApprovalStepRequest> steps;
}

