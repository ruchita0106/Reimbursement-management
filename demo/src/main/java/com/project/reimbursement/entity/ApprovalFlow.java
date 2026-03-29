package com.project.reimbursement.entity;

import com.project.reimbursement.enums.RuleType;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class ApprovalFlow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // e.g., "Standard Flow"

    @ManyToOne
    private Company company;

    // Rule type: SEQUENTIAL, PERCENTAGE, SPECIFIC_APPROVER, HYBRID
    @Enumerated(EnumType.STRING)
    private RuleType ruleType;

    private Integer percentageThreshold; // e.g., 60 for 60% rule
    private Long specificApproverId;     // for CFO-auto-approve rule

    @OneToMany(mappedBy = "approvalFlow", cascade = CascadeType.ALL)
    @OrderBy("stepOrder ASC")
    private List<ApprovalStep> steps;
}
