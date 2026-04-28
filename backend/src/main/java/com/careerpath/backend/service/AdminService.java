package com.careerpath.backend.service;

import com.careerpath.backend.dto.AdminStatsResponse;
import com.careerpath.backend.entity.Role;
import com.careerpath.backend.entity.Status;
import com.careerpath.backend.entity.User;
import com.careerpath.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final AssessmentResultRepository assessmentResultRepository;
    private final MentorAssignmentRepository mentorAssignmentRepository;

    public AdminService(UserRepository userRepository, QuestionRepository questionRepository,
                        AssessmentResultRepository assessmentResultRepository,
                        MentorAssignmentRepository mentorAssignmentRepository) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.assessmentResultRepository = assessmentResultRepository;
        this.mentorAssignmentRepository = mentorAssignmentRepository;
    }

    public List<User> getAllStudents() { return userRepository.findByRole(Role.STUDENT); }
    public List<User> getAllUsers() { return userRepository.findAll(); }

    // Status-based queries
    public List<User> getPendingUsers() { return userRepository.findByStatus(Status.PENDING); }
    public List<User> getApprovedUsers() { return userRepository.findByStatus(Status.APPROVED); }
    public List<User> getUsersByStatus(String status) {
        try {
            Status s = Status.valueOf(status.toUpperCase());
            return userRepository.findByStatus(s);
        } catch (IllegalArgumentException e) {
            return userRepository.findAll();
        }
    }

    @Transactional
    public User approveUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setStatus(Status.APPROVED);
        return userRepository.save(user);
    }

    @Transactional
    public User rejectUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setStatus(Status.REJECTED);
        return userRepository.save(user);
    }

    @Transactional
    public User updateUserStatus(Long id, String status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        try {
            Status s = Status.valueOf(status.toUpperCase());
            user.setStatus(s);
            return userRepository.save(user);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status + ". Valid values: PENDING, APPROVED, REJECTED");
        }
    }

    public void deleteStudent(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getRole() != Role.STUDENT) throw new RuntimeException("Can only delete students");
        userRepository.deleteById(id);
    }

    public AdminStatsResponse getStats() {
        return AdminStatsResponse.builder()
                .totalStudents(userRepository.countByRole(Role.STUDENT))
                .totalAdmins(userRepository.countByRole(Role.ADMIN))
                .totalUsers(userRepository.count())
                .totalQuestions(questionRepository.count())
                .totalAssessmentsTaken(assessmentResultRepository.count())
                .totalMentorAssignments(mentorAssignmentRepository.count()).build();
    }
}
