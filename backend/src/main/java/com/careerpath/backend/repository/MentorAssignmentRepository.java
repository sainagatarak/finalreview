package com.careerpath.backend.repository;

import com.careerpath.backend.entity.MentorAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MentorAssignmentRepository extends JpaRepository<MentorAssignment, Long> {
    List<MentorAssignment> findByMentorId(Long mentorId);
    List<MentorAssignment> findByStudentId(Long studentId);
    Optional<MentorAssignment> findByMentorIdAndStudentId(Long mentorId, Long studentId);
    boolean existsByMentorIdAndStudentId(Long mentorId, Long studentId);
}
