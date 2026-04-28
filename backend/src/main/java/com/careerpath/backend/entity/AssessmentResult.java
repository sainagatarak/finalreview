package com.careerpath.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "assessment_results")
public class AssessmentResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer totalScore;

    @Column(nullable = false)
    private String topCategory;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String recommendation;

    @OneToMany(mappedBy = "assessmentResult", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CategoryScore> categoryScores;

    @Column(name = "taken_at")
    private LocalDateTime takenAt;

    public AssessmentResult() {}

    @PrePersist
    protected void onCreate() { takenAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public String getTopCategory() { return topCategory; }
    public void setTopCategory(String topCategory) { this.topCategory = topCategory; }
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    public List<CategoryScore> getCategoryScores() { return categoryScores; }
    public void setCategoryScores(List<CategoryScore> categoryScores) { this.categoryScores = categoryScores; }
    public LocalDateTime getTakenAt() { return takenAt; }

    public static AssessmentResultBuilder builder() { return new AssessmentResultBuilder(); }

    public static class AssessmentResultBuilder {
        private User user;
        private Integer totalScore;
        private String topCategory, recommendation;

        public AssessmentResultBuilder user(User v) { this.user = v; return this; }
        public AssessmentResultBuilder totalScore(Integer v) { this.totalScore = v; return this; }
        public AssessmentResultBuilder topCategory(String v) { this.topCategory = v; return this; }
        public AssessmentResultBuilder recommendation(String v) { this.recommendation = v; return this; }

        public AssessmentResult build() {
            AssessmentResult r = new AssessmentResult();
            r.user = this.user; r.totalScore = this.totalScore;
            r.topCategory = this.topCategory; r.recommendation = this.recommendation;
            return r;
        }
    }
}
