package com.project.reimbursement.dto;

import com.project.reimbursement.enums.Role;
import lombok.Data;

@Data
public class CreateUserRequest {
    private String name;
    private String email;
    private String password;
    private Role role;        // EMPLOYEE or MANAGER
    private Long managerId;   // optional — assign manager at creation time
}
