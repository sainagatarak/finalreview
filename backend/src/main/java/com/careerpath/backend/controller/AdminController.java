package com.careerpath.backend.controller;

import com.careerpath.backend.dto.AdminStatsResponse;
import com.careerpath.backend.dto.ApiResponse;
import com.careerpath.backend.entity.User;
import com.careerpath.backend.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/students")
    public ResponseEntity<List<Map<String, Object>>> getAllStudents() {
        List<Map<String, Object>> students = adminService.getAllStudents().stream()
                .map(this::userToMap).collect(Collectors.toList());
        return ResponseEntity.ok(students);
    }

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers(
            @RequestParam(required = false) String status) {
        List<User> users;
        if (status != null && !status.isEmpty()) {
            users = adminService.getUsersByStatus(status);
        } else {
            users = adminService.getAllUsers();
        }
        List<Map<String, Object>> result = users.stream()
                .map(this::userToMap).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/admin/pending
     * Get all pending users
     */
    @GetMapping("/pending")
    public ResponseEntity<List<Map<String, Object>>> getPendingUsers() {
        List<Map<String, Object>> pending = adminService.getPendingUsers().stream()
                .map(this::userToMap).collect(Collectors.toList());
        return ResponseEntity.ok(pending);
    }

    /**
     * PATCH /api/admin/users/{id}/status
     * Update user status (approve/reject)
     */
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null || status.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Status is required"));
        }
        User user = adminService.updateUserStatus(id, status);
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("name", user.getName());
        data.put("status", user.getStatus().name());
        return ResponseEntity.ok(ApiResponse.success("User status updated to " + user.getStatus().name(), data));
    }

    /**
     * PATCH /api/admin/users/{id}/approve
     * Approve user
     */
    @PatchMapping("/users/{id}/approve")
    public ResponseEntity<ApiResponse> approveUser(@PathVariable Long id) {
        User user = adminService.approveUser(id);
        return ResponseEntity.ok(ApiResponse.success("User '" + user.getName() + "' approved successfully"));
    }

    /**
     * PATCH /api/admin/users/{id}/reject
     * Reject user
     */
    @PatchMapping("/users/{id}/reject")
    public ResponseEntity<ApiResponse> rejectUser(@PathVariable Long id) {
        User user = adminService.rejectUser(id);
        return ResponseEntity.ok(ApiResponse.success("User '" + user.getName() + "' rejected"));
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<ApiResponse> deleteStudent(@PathVariable Long id) {
        adminService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully"));
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    private Map<String, Object> userToMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("role", user.getRole().name());
        map.put("status", user.getStatus().name());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }
}
