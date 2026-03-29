package com.project.reimbursement.dto;

import com.project.reimbursement.enums.Role;
import lombok.Data;

@Data
public class AssignRoleRequest {
    private Role role;
}
