package com.careerpath.backend.repository;

import com.careerpath.backend.entity.MentorTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MentorTaskRepository extends JpaRepository<MentorTask, Long> {
    List<MentorTask> findByAssignmentId(Long assignmentId);
    List<MentorTask> findByAssignmentIdOrderByCreatedAtDesc(Long assignmentId);
}
