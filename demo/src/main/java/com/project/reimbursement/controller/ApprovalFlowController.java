package com.project.reimbursement.controller;

import com.project.reimbursement.dto.CreateApprovalFlowRequest;
import com.project.reimbursement.entity.ApprovalFlow;
import com.project.reimbursement.service.ApprovalFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/approval-flows")
public class ApprovalFlowController {

    @Autowired
    private ApprovalFlowService approvalFlowService;

    // ── ADMIN: Create a new flow ─────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<ApprovalFlow> createFlow(
            @RequestBody CreateApprovalFlowRequest request) {
        return ResponseEntity.ok(approvalFlowService.createApprovalFlow(request));
    }

    // ── ADMIN: Get all flows ─────────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<ApprovalFlow>> getAllFlows() {
        return ResponseEntity.ok(approvalFlowService.getAllFlows());
    }

    // ── ADMIN: View one flow with its steps ──────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ApprovalFlow> getFlow(@PathVariable Long id) {
        return ResponseEntity.ok(approvalFlowService.getFlowById(id));
    }

    // ── ADMIN: Update a flow ─────────────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<ApprovalFlow> updateFlow(
            @PathVariable Long id,
            @RequestBody CreateApprovalFlowRequest request) {
        return ResponseEntity.ok(approvalFlowService.updateApprovalFlow(id, request));
    }

    // ── ADMIN: Delete a flow ─────────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFlow(@PathVariable Long id) {
        approvalFlowService.deleteApprovalFlow(id);
        return ResponseEntity.ok("Approval flow deleted successfully");
    }
}
