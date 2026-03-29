package com.project.reimbursement.repository;

import com.project.reimbursement.entity.ApprovalFlow;
import com.project.reimbursement.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalFlowRepository extends JpaRepository<ApprovalFlow, Long> {
    List<ApprovalFlow> findByCompany(Company company);
}
