package com.project.reimbursement.controller;

import com.project.reimbursement.service.ReportsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/reports")
public class ReportsController {

    @Autowired
    private ReportsService reportsService;

    // ── ADMIN: Monthly expense summary ───────────────────────────────────────
    @GetMapping("/monthly")
    public ResponseEntity<Map<String, Object>> getMonthlyExpenseSummary(
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(reportsService.getMonthlyExpenseSummary(year, month));
    }

    // ── EMPLOYEE: Personal monthly summary ────────────────────────────────────
    @GetMapping("/my-monthly")
    public ResponseEntity<Map<String, Object>> getEmployeeExpenseSummary(
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(reportsService.getEmployeeExpenseSummary(year, month));
    }

    // ── ADMIN: Annual summary ────────────────────────────────────────────────
    @GetMapping("/annual")
    public ResponseEntity<Map<String, Object>> getAnnualSummary(
            @RequestParam int year) {
        return ResponseEntity.ok(reportsService.getAnnualSummary(year));
    }

    // ── MANAGER: Department summary ──────────────────────────────────────────
    @GetMapping("/department/{managerId}")
    public ResponseEntity<Map<String, Object>> getDepartmentSummary(
            @PathVariable Long managerId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(reportsService.getDepartmentSummary(managerId, year, month));
    }
}
