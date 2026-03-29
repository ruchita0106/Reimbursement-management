package com.project.reimbursement.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ApprovalStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ApprovalFlow approvalFlow;

    private Integer stepOrder; // 1, 2, 3...

    @ManyToOne
    private User approver;

    private Boolean isManagerApprover; // true = use employee's assigned manager
}
