package com.careerpath.backend.repository;

import com.careerpath.backend.entity.Role;
import com.careerpath.backend.entity.Status;
import com.careerpath.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
    long countByRole(Role role);

    // Status-based queries
    List<User> findByStatus(Status status);
    List<User> findByRoleAndStatus(Role role, Status status);
    long countByStatus(Status status);
    long countByRoleAndStatus(Role role, Status status);
}
