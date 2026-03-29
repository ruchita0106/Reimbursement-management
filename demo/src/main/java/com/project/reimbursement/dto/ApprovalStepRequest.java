package com.project.reimbursement.dto;

import lombok.Data;

@Data
public class ApprovalStepRequest {
    private Integer stepOrder;
    private Long approverId;            // specific approver user ID
    private Boolean isManagerApprover;  // true = use employee's manager
}

