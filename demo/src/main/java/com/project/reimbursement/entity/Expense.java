package com.project.reimbursement.entity;

import com.project.reimbursement.enums.ExpenseStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "expense")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User submittedBy;

    private Double amount;
    private String originalCurrency;   // currency employee typed in
    private Double convertedAmount;    // auto-converted to company currency

    private String category;           // Food, Travel, Hotel, etc.

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDate expenseDate;
    private String receiptPath;        // file path after upload

    @Enumerated(EnumType.STRING)
    private ExpenseStatus status;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = ExpenseStatus.PENDING;
        }
    }
}
