package com.careerpath.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mentor_tasks")
public class MentorTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private MentorAssignment assignment;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    private String link;

    @Column(nullable = false)
    private Boolean completed;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public MentorTask() {}

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (completed == null) completed = false;
    }

    public Long getId() { return id; }
    public MentorAssignment getAssignment() { return assignment; }
    public void setAssignment(MentorAssignment assignment) { this.assignment = assignment; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static MentorTaskBuilder builder() { return new MentorTaskBuilder(); }

    public static class MentorTaskBuilder {
        private MentorAssignment assignment;
        private String title, description, link;
        private Boolean completed;

        public MentorTaskBuilder assignment(MentorAssignment v) { this.assignment = v; return this; }
        public MentorTaskBuilder title(String v) { this.title = v; return this; }
        public MentorTaskBuilder description(String v) { this.description = v; return this; }
        public MentorTaskBuilder link(String v) { this.link = v; return this; }
        public MentorTaskBuilder completed(Boolean v) { this.completed = v; return this; }

        public MentorTask build() {
            MentorTask t = new MentorTask();
            t.assignment = this.assignment; t.title = this.title;
            t.description = this.description; t.link = this.link;
            t.completed = this.completed;
            return t;
        }
    }
}
