package com.project.reimbursement.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class SubmitExpenseRequest {
    private Double amount;
    private String originalCurrency;  // e.g. "USD", "EUR"
    private String category;
    private String description;
    private LocalDate expenseDate;
}
