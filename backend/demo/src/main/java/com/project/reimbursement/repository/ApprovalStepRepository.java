package com.project.reimbursement.repository;

import com.project.reimbursement.entity.ApprovalStep;
import com.project.reimbursement.entity.ApprovalFlow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {
    List<ApprovalStep> findByApprovalFlowOrderByStepOrder(ApprovalFlow approvalFlow);
}
