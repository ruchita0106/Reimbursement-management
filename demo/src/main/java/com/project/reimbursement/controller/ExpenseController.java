package com.project.reimbursement.controller;

import com.project.reimbursement.dto.ApproveRejectRequest;
import com.project.reimbursement.dto.AssignApprovalFlowRequest;
import com.project.reimbursement.dto.SubmitExpenseRequest;
import com.project.reimbursement.entity.Expense;
import com.project.reimbursement.entity.ExpenseApprovalRecord;
import com.project.reimbursement.enums.ExpenseStatus;
import com.project.reimbursement.service.ApprovalWorkflowService;
import com.project.reimbursement.service.ExpenseService;
import com.project.reimbursement.service.OCRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private ApprovalWorkflowService approvalWorkflowService;

    @Autowired
    private OCRService ocrService;

    // ── EMPLOYEE: Submit expense ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<Expense> submitExpense(
            @RequestBody SubmitExpenseRequest request) {
        return ResponseEntity.ok(expenseService.submitExpense(request));
    }

    // ── EMPLOYEE: Upload receipt image ───────────────────────────────────────
    @PostMapping("/{id}/receipt")
    public ResponseEntity<String> uploadReceipt(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {

        // Save file to local folder
        String folder = "receipts/";
        new File(folder).mkdirs();
        String filePath = folder + id + "_" + file.getOriginalFilename();
        file.transferTo(new File(filePath));

        // Save path to expense record
        Expense expense = expenseService.getExpenseById(id);
        expense.setReceiptPath(filePath);

        return ResponseEntity.ok("Receipt uploaded: " + filePath);
    }

    // ── EMPLOYEE: Upload receipt with OCR processing ───────────────────────────
    @PostMapping("/{id}/receipt-ocr")
    public ResponseEntity<Map<String, String>> uploadReceiptWithOCR(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws Exception {

        // Process receipt with OCR
        Map<String, String> ocrData = ocrService.processReceipt(file);

        // Save file to local folder
        String folder = "receipts/";
        new File(folder).mkdirs();
        String filePath = folder + id + "_" + file.getOriginalFilename();
        file.transferTo(new File(filePath));

        // Update expense with extracted data
        Expense expense = expenseService.getExpenseById(id);
        expense.setReceiptPath(filePath);
        // Could update amount/date if needed from OCR data
        expenseService.save(expense);

        return ResponseEntity.ok(ocrData);
    }

    // ── EMPLOYEE: My expenses ────────────────────────────────────────────────
    @GetMapping("/my")
    public ResponseEntity<List<Expense>> getMyExpenses() {
        return ResponseEntity.ok(expenseService.getMyExpenses());
    }

    // ── EMPLOYEE: My expenses filtered by status ─────────────────────────────
    // Usage: GET /expenses/my/filter?status=PENDING
    @GetMapping("/my/filter")
    public ResponseEntity<List<Expense>> getMyExpensesByStatus(
            @RequestParam ExpenseStatus status) {
        return ResponseEntity.ok(expenseService.getMyExpensesByStatus(status));
    }

    // ── EMPLOYEE: My dashboard summary ───────────────────────────────────────
    @GetMapping("/my/summary")
    public ResponseEntity<Map<String, Long>> getMyExpenseSummary() {
        return ResponseEntity.ok(expenseService.getMyExpenseSummary());
    }

    // ── ADMIN: All expenses ──────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Expense>> getAllExpenses(
            @RequestParam(required = false) ExpenseStatus status) {
        if (status != null) {
            return ResponseEntity.ok(expenseService.getAllExpensesByStatus(status));
        }
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }

    // ── ADMIN: Dashboard summary ─────────────────────────────────────────────
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> getDashboardSummary() {
        return ResponseEntity.ok(expenseService.getDashboardSummary());
    }

    // ── ADMIN/MANAGER: View single expense ───────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpenseById(id));
    }

    // ── MANAGER: Team expenses ───────────────────────────────────────────────
    @GetMapping("/team")
    public ResponseEntity<List<Expense>> getTeamExpenses(
            @RequestParam(required = false) ExpenseStatus status) {
        if (status != null) {
            return ResponseEntity.ok(expenseService.getTeamExpensesByStatus(status));
        }
        return ResponseEntity.ok(expenseService.getTeamExpenses());
    }

    // ── MANAGER/APPROVER: Get expenses pending for current user ──────────────
    @GetMapping("/pending")
    public ResponseEntity<List<Expense>> getPendingApprovals() {
        return ResponseEntity.ok(approvalWorkflowService.getPendingForCurrentUser());
    }

    // ── MANAGER/APPROVER: Approve expense ────────────────────────────────────
    @PostMapping("/{id}/approve")
    public ResponseEntity<Expense> approveExpense(
            @PathVariable Long id,
            @RequestBody ApproveRejectRequest request) {
        return ResponseEntity.ok(approvalWorkflowService.approveExpense(id, request));
    }

    // ── MANAGER/APPROVER: Reject expense ─────────────────────────────────────
    @PostMapping("/{id}/reject")
    public ResponseEntity<Expense> rejectExpense(
            @PathVariable Long id,
            @RequestBody ApproveRejectRequest request) {
        return ResponseEntity.ok(approvalWorkflowService.rejectExpense(id, request));
    }

    // ── ADMIN/MANAGER: View approval history ─────────────────────────────────
    @GetMapping("/{id}/approval-history")
    public ResponseEntity<List<ExpenseApprovalRecord>> getApprovalHistory(
            @PathVariable Long id) {
        return ResponseEntity.ok(approvalWorkflowService.getApprovalHistory(id));
    }

    // ── ADMIN: Assign approval flow to expense ──────────────────────────────
    @PostMapping("/{id}/assign-flow")
    public ResponseEntity<Expense> assignApprovalFlow(
            @PathVariable Long id,
            @RequestBody AssignApprovalFlowRequest request) {
        return ResponseEntity.ok(expenseService.assignApprovalFlow(id, request.getApprovalFlowId()));
    }
}
