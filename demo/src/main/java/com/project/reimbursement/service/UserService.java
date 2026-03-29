package com.project.reimbursement.service;

import com.project.reimbursement.dto.AssignManagerRequest;
import com.project.reimbursement.dto.AssignRoleRequest;
import com.project.reimbursement.dto.CreateUserRequest;
import com.project.reimbursement.entity.User;
import com.project.reimbursement.enums.Role;
import com.project.reimbursement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Create employee or manager (called by Admin)
    public User createUser(CreateUserRequest request) {

        // Check duplicate email
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists: " + request.getEmail());
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole()); // EMPLOYEE or MANAGER

        // If manager is specified during creation, assign immediately
        if (request.getManagerId() != null) {
            User manager = userRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new RuntimeException("Manager not found"));

            if (manager.getRole() != Role.MANAGER && manager.getRole() != Role.ADMIN) {
                throw new RuntimeException("Assigned user is not a Manager or Admin");
            }
            user.setManager(manager);
        }

        return userRepository.save(user);
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get single user
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    // Change role of a user
    public User assignRole(Long userId, AssignRoleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole(request.getRole());
        return userRepository.save(user);
    }

    // Assign manager to employee
    public User assignManager(Long employeeId, AssignManagerRequest request) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        User manager = userRepository.findById(request.getManagerId())
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        if (manager.getRole() != Role.MANAGER && manager.getRole() != Role.ADMIN) {
            throw new RuntimeException("Assigned user is not a Manager or Admin");
        }

        // Prevent self-assignment
        if (employeeId.equals(request.getManagerId())) {
            throw new RuntimeException("Employee cannot be their own manager");
        }

        employee.setManager(manager);
        return userRepository.save(employee);
    }

    // Delete user
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    // Get all employees under a manager
    public List<User> getTeamByManager(Long managerId) {
        return userRepository.findByManagerId(managerId);
    }
}
