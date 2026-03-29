package com.project.reimbursement.entity;

import com.project.reimbursement.enums.ApprovalDecision;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class ExpenseApprovalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Expense expense;

    @ManyToOne
    private ApprovalStep step;

    @ManyToOne
    private User decidedBy;

    @Enumerated(EnumType.STRING)
    private ApprovalDecision decision; // APPROVED, REJECTED, PENDING

    private String comments;
    private LocalDateTime decidedAt;
}
