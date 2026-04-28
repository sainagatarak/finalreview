package com.careerpath.backend.dto;

public class AdminStatsResponse {
    private long totalStudents;
    private long totalAdmins;
    private long totalUsers;
    private long totalQuestions;
    private long totalAssessmentsTaken;
    private long totalMentorAssignments;

    public AdminStatsResponse() {}

    public long getTotalStudents() { return totalStudents; }
    public long getTotalAdmins() { return totalAdmins; }
    public long getTotalUsers() { return totalUsers; }
    public long getTotalQuestions() { return totalQuestions; }
    public long getTotalAssessmentsTaken() { return totalAssessmentsTaken; }
    public long getTotalMentorAssignments() { return totalMentorAssignments; }

    public static AdminStatsResponseBuilder builder() { return new AdminStatsResponseBuilder(); }

    public static class AdminStatsResponseBuilder {
        private long totalStudents, totalAdmins, totalUsers, totalQuestions, totalAssessmentsTaken, totalMentorAssignments;

        public AdminStatsResponseBuilder totalStudents(long v) { this.totalStudents = v; return this; }
        public AdminStatsResponseBuilder totalAdmins(long v) { this.totalAdmins = v; return this; }
        public AdminStatsResponseBuilder totalUsers(long v) { this.totalUsers = v; return this; }
        public AdminStatsResponseBuilder totalQuestions(long v) { this.totalQuestions = v; return this; }
        public AdminStatsResponseBuilder totalAssessmentsTaken(long v) { this.totalAssessmentsTaken = v; return this; }
        public AdminStatsResponseBuilder totalMentorAssignments(long v) { this.totalMentorAssignments = v; return this; }

        public AdminStatsResponse build() {
            AdminStatsResponse r = new AdminStatsResponse();
            r.totalStudents = this.totalStudents; r.totalAdmins = this.totalAdmins;
            r.totalUsers = this.totalUsers; r.totalQuestions = this.totalQuestions;
            r.totalAssessmentsTaken = this.totalAssessmentsTaken;
            r.totalMentorAssignments = this.totalMentorAssignments;
            return r;
        }
    }
}
