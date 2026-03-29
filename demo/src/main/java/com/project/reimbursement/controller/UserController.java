package com.project.reimbursement.controller;

import com.project.reimbursement.dto.AssignManagerRequest;
import com.project.reimbursement.dto.AssignRoleRequest;
import com.project.reimbursement.dto.CreateUserRequest;
import com.project.reimbursement.entity.User;
import com.project.reimbursement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    // Admin creates a new employee or manager
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(userService.createUser(request));
    }

    // Admin gets all users in the company
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Admin gets one user by ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Admin changes a user's role
    @PutMapping("/{id}/role")
    public ResponseEntity<User> assignRole(@PathVariable Long id,
                                           @RequestBody AssignRoleRequest request) {
        return ResponseEntity.ok(userService.assignRole(id, request));
    }

    // Admin assigns a manager to an employee
    @PutMapping("/{id}/manager")
    public ResponseEntity<User> assignManager(@PathVariable Long id,
                                              @RequestBody AssignManagerRequest request) {
        return ResponseEntity.ok(userService.assignManager(id, request));
    }

    // Admin deletes a user
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    // Get all employees under a specific manager
    @GetMapping("/manager/{managerId}/team")
    public ResponseEntity<List<User>> getTeam(@PathVariable Long managerId) {
        return ResponseEntity.ok(userService.getTeamByManager(managerId));
    }
}
