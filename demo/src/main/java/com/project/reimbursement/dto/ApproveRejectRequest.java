package com.project.reimbursement.dto;

import com.project.reimbursement.enums.ApprovalDecision;
import lombok.Data;

@Data
public class ApproveRejectRequest {
    private ApprovalDecision decision;  // APPROVED or REJECTED
    private String comments;
}

