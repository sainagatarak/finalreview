package com.careerpath.backend.controller;

import com.careerpath.backend.dto.*;
import com.careerpath.backend.entity.Question;
import com.careerpath.backend.service.AssessmentService;
import com.careerpath.backend.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assessment")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final JwtUtil jwtUtil;

    public AssessmentController(AssessmentService assessmentService, JwtUtil jwtUtil) {
        this.assessmentService = assessmentService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/questions")
    public ResponseEntity<List<Question>> getAllQuestions() {
        return ResponseEntity.ok(assessmentService.getAllQuestions());
    }

    @GetMapping("/questions/{id}")
    public ResponseEntity<Question> getQuestion(@PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.getQuestionById(id));
    }

    @PostMapping("/questions")
    public ResponseEntity<Question> createQuestion(@Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.ok(assessmentService.createQuestion(request));
    }

    @PutMapping("/questions/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.ok(assessmentService.updateQuestion(id, request));
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<ApiResponse> deleteQuestion(@PathVariable Long id) {
        assessmentService.deleteQuestion(id);
        return ResponseEntity.ok(ApiResponse.success("Question deleted successfully"));
    }

    @PostMapping("/submit")
    public ResponseEntity<AssessmentResultResponse> submitAssessment(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody AssessmentSubmission submission) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        return ResponseEntity.ok(assessmentService.submitAssessment(userId, submission));
    }

    @GetMapping("/results")
    public ResponseEntity<List<AssessmentResultResponse>> getMyResults(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        return ResponseEntity.ok(assessmentService.getResultsForUser(userId));
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<AssessmentResultResponse> getResult(@PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.getResultById(id));
    }
}
