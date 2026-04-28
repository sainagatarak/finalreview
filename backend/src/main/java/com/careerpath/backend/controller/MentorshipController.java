package com.careerpath.backend.controller;

import com.careerpath.backend.dto.ApiResponse;
import com.careerpath.backend.dto.MentorTaskRequest;
import com.careerpath.backend.entity.MentorAssignment;
import com.careerpath.backend.entity.MentorTask;
import com.careerpath.backend.service.MentorshipService;
import com.careerpath.backend.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/mentorship")
public class MentorshipController {

    private final MentorshipService mentorshipService;
    private final JwtUtil jwtUtil;

    public MentorshipController(MentorshipService mentorshipService, JwtUtil jwtUtil) {
        this.mentorshipService = mentorshipService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/assign/{studentId}")
    public ResponseEntity<ApiResponse> assignMentor(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long studentId) {
        String token = authHeader.substring(7);
        Long mentorId = jwtUtil.extractUserId(token);
        MentorAssignment assignment = mentorshipService.assignMentor(mentorId, studentId);

        Map<String, Object> data = new HashMap<>();
        data.put("assignmentId", assignment.getId());
        data.put("studentId", studentId);
        data.put("mentorId", mentorId);
        return ResponseEntity.ok(ApiResponse.success("Mentor assigned and welcome email sent!", data));
    }

    @GetMapping("/my-students")
    public ResponseEntity<List<Map<String, Object>>> getMyStudents(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long mentorId = jwtUtil.extractUserId(token);

        List<Map<String, Object>> assignments = mentorshipService.getMentorAssignments(mentorId).stream()
                .map(a -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("assignmentId", a.getId());
                    map.put("studentId", a.getStudent().getId());
                    map.put("studentName", a.getStudent().getName());
                    map.put("studentEmail", a.getStudent().getEmail());
                    map.put("assignedAt", a.getAssignedAt());
                    map.put("welcomeEmailSent", a.getWelcomeEmailSent());
                    return map;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/my-mentors")
    public ResponseEntity<List<Map<String, Object>>> getMyMentors(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long studentId = jwtUtil.extractUserId(token);

        List<Map<String, Object>> mentors = mentorshipService.getStudentMentors(studentId).stream()
                .map(a -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("assignmentId", a.getId());
                    map.put("mentorId", a.getMentor().getId());
                    map.put("mentorName", a.getMentor().getName());
                    map.put("mentorEmail", a.getMentor().getEmail());
                    map.put("assignedAt", a.getAssignedAt());
                    return map;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(mentors);
    }

    @PostMapping("/tasks/{assignmentId}")
    public ResponseEntity<ApiResponse> sendTask(
            @PathVariable Long assignmentId,
            @RequestBody MentorTaskRequest request) {
        MentorTask task = mentorshipService.sendTask(assignmentId, request);
        Map<String, Object> data = new HashMap<>();
        data.put("taskId", task.getId());
        data.put("title", task.getTitle());
        return ResponseEntity.ok(ApiResponse.success("Task sent and student notified via email!", data));
    }

    @GetMapping("/tasks/{assignmentId}")
    public ResponseEntity<List<Map<String, Object>>> getTasks(@PathVariable Long assignmentId) {
        List<Map<String, Object>> tasks = mentorshipService.getTasks(assignmentId).stream()
                .map(t -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("taskId", t.getId());
                    map.put("title", t.getTitle());
                    map.put("description", t.getDescription());
                    map.put("link", t.getLink());
                    map.put("completed", t.getCompleted());
                    map.put("createdAt", t.getCreatedAt());
                    return map;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(tasks);
    }

    @PutMapping("/tasks/{taskId}/complete")
    public ResponseEntity<ApiResponse> completeTask(@PathVariable Long taskId) {
        mentorshipService.completeTask(taskId);
        return ResponseEntity.ok(ApiResponse.success("Task marked as completed"));
    }
}
