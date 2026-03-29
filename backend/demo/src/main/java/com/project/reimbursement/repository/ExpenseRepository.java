package com.project.reimbursement.repository;

import com.project.reimbursement.entity.Expense;
import com.project.reimbursement.entity.User;
import com.project.reimbursement.enums.ExpenseStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Employee's own expenses
    List<Expense> findBySubmittedBy(User user);
    List<Expense> findBySubmittedByAndStatus(User user, ExpenseStatus status);

    // Admin filters
    List<Expense> findByStatus(ExpenseStatus status);

    // Manager team expenses
    List<Expense> findBySubmittedByIn(List<User> users);
    List<Expense> findBySubmittedByInAndStatus(List<User> users, ExpenseStatus status);

    // Count queries for dashboard cards
    long countByStatus(ExpenseStatus status);
    long countBySubmittedBy(User user);
    long countBySubmittedByAndStatus(User user, ExpenseStatus status);
}
