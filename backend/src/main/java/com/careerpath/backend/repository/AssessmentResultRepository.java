package com.careerpath.backend.repository;

import com.careerpath.backend.entity.AssessmentResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, Long> {
    List<AssessmentResult> findByUserId(Long userId);
    List<AssessmentResult> findByUserIdOrderByTakenAtDesc(Long userId);
}
