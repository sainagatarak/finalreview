package com.careerpath.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mentor_assignments")
public class MentorAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentor_id", nullable = false)
    private User mentor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    @Column(name = "welcome_email_sent")
    private Boolean welcomeEmailSent;

    public MentorAssignment() {}

    @PrePersist
    protected void onCreate() {
        assignedAt = LocalDateTime.now();
        if (welcomeEmailSent == null) welcomeEmailSent = false;
    }

    public Long getId() { return id; }
    public User getMentor() { return mentor; }
    public void setMentor(User mentor) { this.mentor = mentor; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public Boolean getWelcomeEmailSent() { return welcomeEmailSent; }
    public void setWelcomeEmailSent(Boolean welcomeEmailSent) { this.welcomeEmailSent = welcomeEmailSent; }

    public static MentorAssignmentBuilder builder() { return new MentorAssignmentBuilder(); }

    public static class MentorAssignmentBuilder {
        private User mentor, student;
        private Boolean welcomeEmailSent;

        public MentorAssignmentBuilder mentor(User v) { this.mentor = v; return this; }
        public MentorAssignmentBuilder student(User v) { this.student = v; return this; }
        public MentorAssignmentBuilder welcomeEmailSent(Boolean v) { this.welcomeEmailSent = v; return this; }

        public MentorAssignment build() {
            MentorAssignment a = new MentorAssignment();
            a.mentor = this.mentor; a.student = this.student;
            a.welcomeEmailSent = this.welcomeEmailSent;
            return a;
        }
    }
}
