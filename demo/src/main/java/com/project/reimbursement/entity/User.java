package com.project.reimbursement.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.reimbursement.enums.Role;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;

    @JsonIgnore  // never send password in response
    private String password;

    private String contactNo;

    @Enumerated(EnumType.STRING)
    private Role role;

    @ManyToOne
    private Company company;

    // Self-referencing — employee points to their manager
    @ManyToOne
    @JoinColumn(name = "manager_id")
    private User manager;
}
