package com.project.reimbursement.dto;

import com.project.reimbursement.enums.Role;
import lombok.Data;

@Data
public class SignupRequest {
    private String name;
    private String email;
    private String password;
    /** Ignored when this is the first user in the system (that account becomes ADMIN). */
    private Role role;
}
