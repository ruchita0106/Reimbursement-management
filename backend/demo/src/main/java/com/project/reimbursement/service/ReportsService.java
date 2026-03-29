package com.project.reimbursement.service;

import com.project.reimbursement.entity.Expense;
import com.project.reimbursement.entity.User;
import com.project.reimbursement.enums.ExpenseStatus;
import com.project.reimbursement.repository.ExpenseRepository;
import com.project.reimbursement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportsService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private UserRepository userRepository;

    // Get current user
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ── Monthly expense summary for admin dashboard ──────────────────────────
    public Map<String, Object> getMonthlyExpenseSummary(int year, int month) {
        List<Expense> allExpenses = expenseRepository.findAll();
        YearMonth yearMonth = YearMonth.of(year, month);

        Map<String, Object> summary = new HashMap<>();

        // Filter expenses for the given month
        List<Expense> monthlyExpenses = allExpenses.stream()
                .filter(e -> e.getExpenseDate() != null &&
                        YearMonth.from(e.getExpenseDate()).equals(yearMonth))
                .collect(Collectors.toList());

        // Total amount in company currency
        Double totalAmount = monthlyExpenses.stream()
                .mapToDouble(e -> e.getConvertedAmount() != null ? e.getConvertedAmount() : 0)
                .sum();

        // Count by status
        long pending = monthlyExpenses.stream()
                .filter(e -> e.getStatus() == ExpenseStatus.PENDING || e.getStatus() == ExpenseStatus.IN_REVIEW)
                .count();

        long approved = monthlyExpenses.stream()
                .filter(e -> e.getStatus() == ExpenseStatus.APPROVED)
                .count();

        long rejected = monthlyExpenses.stream()
                .filter(e -> e.getStatus() == ExpenseStatus.REJECTED)
                .count();

        // Count by category
        Map<String, Long> categoryCount = monthlyExpenses.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getCategory() != null ? e.getCategory() : "Other",
                        Collectors.counting()
                ));

        // Sum by category
        Map<String, Double> categorySum = monthlyExpenses.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getCategory() != null ? e.getCategory() : "Other",
                        Collectors.summingDouble(e -> e.getConvertedAmount() != null ? e.getConvertedAmount() : 0)
                ));

        // Top expenses
        List<Map<String, Object>> topExpenses = monthlyExpenses.stream()
                .sorted(Comparator.comparingDouble((Expense e) -> e.getConvertedAmount() != null ? e.getConvertedAmount() : 0).reversed())
                .limit(10)
                .map(e -> {
                    Map<String, Object> exp = new HashMap<>();
                    exp.put("id", e.getId());
                    exp.put("amount", e.getConvertedAmount());
                    exp.put("category", e.getCategory());
                    exp.put("description", e.getDescription());
                    exp.put("submittedBy", e.getSubmittedBy().getName());
                    exp.put("status", e.getStatus());
                    return exp;
                })
                .collect(Collectors.toList());

        // Top employees by expense count
        Map<String, Long> topEmployees = monthlyExpenses.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getSubmittedBy().getName(),
                        Collectors.counting()
                ));

        // Build response
        summary.put("yearMonth", yearMonth.toString());
        summary.put("totalExpenses", monthlyExpenses.size());
        summary.put("totalAmount", Math.round(totalAmount * 100.0) / 100.0);
        summary.put("statuses", Map.of(
                "pending", pending,
                "approved", approved,
                "rejected", rejected
        ));
        summary.put("categories", Map.of(
                "count", categoryCount,
                "sum", categorySum
        ));
        summary.put("topExpenses", topExpenses);
        summary.put("topEmployees", topEmployees);

        return summary;
    }

    // ── Employee expense summary ─────────────────────────────────────────────
    public Map<String, Object> getEmployeeExpenseSummary(int year, int month) {
        User currentUser = getCurrentUser();
        List<Expense> employeeExpenses = expenseRepository.findBySubmittedBy(currentUser);
        YearMonth yearMonth = YearMonth.of(year, month);

        Map<String, Object> summary = new HashMap<>();

        // Filter for month
        List<Expense> monthlyExpenses = employeeExpenses.stream()
                .filter(e -> e.getExpenseDate() != null &&
                        YearMonth.from(e.getExpenseDate()).equals(yearMonth))
                .collect(Collectors.toList());

        Double totalAmount = monthlyExpenses.stream()
                .mapToDouble(e -> e.getConvertedAmount() != null ? e.getConvertedAmount() : 0)
                .sum();

        long pending = monthlyExpenses.stream()
                .filter(e -> e.getStatus() == ExpenseStatus.PENDING || e.getStatus() == ExpenseStatus.IN_REVIEW)
                .count();

        long approved = monthlyExpenses.stream()
                .filter(e -> e.getStatus() == ExpenseStatus.APPROVED)
                .count();

        long rejected = monthlyExpenses.stream()
                .filter(e -> e.getStatus() == ExpenseStatus.REJECTED)
                .count();

        Map<String, Long> categoryCount = monthlyExpenses.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getCategory() != null ? e.getCategory() : "Other",
                        Collectors.counting()
                ));

        summary.put("yearMonth", yearMonth.toString());
        summary.put("employeeName", currentUser.getName());
        summary.put("totalExpenses", monthlyExpenses.size());
        summary.put("totalAmount", Math.round(totalAmount * 100.0) / 100.0);
        summary.put("statuses", Map.of(
                "pending", pending,
                "approved", approved,
                "rejected", rejected
        ));
        summary.put("categories", categoryCount);

        return summary;
    }

    // ── Annual summary ───────────────────────────────────────────────────────
    public Map<String, Object> getAnnualSummary(int year) {
        List<Expense> allExpenses = expenseRepository.findAll();

        Map<String, Object> summary = new HashMap<>();
        Map<String, Object> monthlyData = new HashMap<>();

        // Aggregate by month
        for (int month = 1; month <= 12; month++) {
            int finalMonth = month;
            YearMonth yearMonth = YearMonth.of(year, month);

            List<Expense> monthlyExpenses = allExpenses.stream()
                    .filter(e -> e.getExpenseDate() != null &&
                            YearMonth.from(e.getExpenseDate()).equals(yearMonth))
                    .collect(Collectors.toList());

            if (!monthlyExpenses.isEmpty()) {
                Double total = monthlyExpenses.stream()
                        .mapToDouble(e -> e.getConvertedAmount() != null ? e.getConvertedAmount() : 0)
                        .sum();

                monthlyData.put(String.format("%02d-%d", finalMonth, year), Map.of(
                        "count", monthlyExpenses.size(),
                        "total", Math.round(total * 100.0) / 100.0
                ));
            }
        }

        // Total for year
        List<Expense> yearExpenses = allExpenses.stream()
                .filter(e -> e.getExpenseDate() != null && e.getExpenseDate().getYear() == year)
                .collect(Collectors.toList());

        Double yearTotal = yearExpenses.stream()
                .mapToDouble(e -> e.getConvertedAmount() != null ? e.getConvertedAmount() : 0)
                .sum();

        summary.put("year", year);
        summary.put("totalExpenses", yearExpenses.size());
        summary.put("totalAmount", Math.round(yearTotal * 100.0) / 100.0);
        summary.put("monthlyBreakdown", monthlyData);

        return summary;
    }

    // ── Department-wide summary (by manager) ──────────────────────────────────
    public Map<String, Object> getDepartmentSummary(Long managerId, int year, int month) {
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        List<User> teamMembers = userRepository.findByManagerId(managerId);
        YearMonth yearMonth = YearMonth.of(year, month);

        Map<String, Object> summary = new HashMap<>();

        // Get all team expenses
        List<Expense> teamExpenses = expenseRepository.findBySubmittedByIn(teamMembers);

        // Filter for month
        List<Expense> monthlyExpenses = teamExpenses.stream()
                .filter(e -> e.getExpenseDate() != null &&
                        YearMonth.from(e.getExpenseDate()).equals(yearMonth))
                .collect(Collectors.toList());

        Double totalAmount = monthlyExpenses.stream()
                .mapToDouble(e -> e.getConvertedAmount() != null ? e.getConvertedAmount() : 0)
                .sum();

        // Per-employee summary
        Map<String, Map<String, Object>> employeeSummary = monthlyExpenses.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getSubmittedBy().getName(),
                        Collectors.teeing(
                                Collectors.counting(),
                                Collectors.summingDouble(e -> e.getConvertedAmount() != null ? e.getConvertedAmount() : 0),
                                (count, total) -> Map.of(
                                        "expenseCount", count,
                                        "totalAmount", Math.round(total * 100.0) / 100.0
                                )
                        )
                ));

        summary.put("department", manager.getName() + "'s Team");
        summary.put("yearMonth", yearMonth.toString());
        summary.put("teamSize", teamMembers.size());
        summary.put("totalExpenses", monthlyExpenses.size());
        summary.put("totalAmount", Math.round(totalAmount * 100.0) / 100.0);
        summary.put("employeeSummary", employeeSummary);

        return summary;
    }
}
