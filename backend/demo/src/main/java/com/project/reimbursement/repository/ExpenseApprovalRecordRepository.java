package com.project.reimbursement.repository;

import com.project.reimbursement.entity.Expense;
import com.project.reimbursement.entity.ExpenseApprovalRecord;
import com.project.reimbursement.entity.ApprovalStep;
import com.project.reimbursement.enums.ApprovalDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseApprovalRecordRepository extends JpaRepository<ExpenseApprovalRecord, Long> {
    List<ExpenseApprovalRecord> findByExpense(Expense expense);
    Optional<ExpenseApprovalRecord> findByExpenseAndStep(Expense expense, ApprovalStep step);
    List<ExpenseApprovalRecord> findByExpenseAndDecision(Expense expense, ApprovalDecision decision);
}
