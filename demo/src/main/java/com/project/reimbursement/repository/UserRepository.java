package com.project.reimbursement.repository;

import com.project.reimbursement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByManagerId(Long managerId); // all employees under a manager
}
