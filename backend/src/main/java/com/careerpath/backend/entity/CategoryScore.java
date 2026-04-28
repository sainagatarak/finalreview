package com.careerpath.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "category_scores")
public class CategoryScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Integer score;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id", nullable = false)
    @JsonIgnore
    private AssessmentResult assessmentResult;

    public CategoryScore() {}

    public Long getId() { return id; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public AssessmentResult getAssessmentResult() { return assessmentResult; }
    public void setAssessmentResult(AssessmentResult assessmentResult) { this.assessmentResult = assessmentResult; }

    public static CategoryScoreBuilder builder() { return new CategoryScoreBuilder(); }

    public static class CategoryScoreBuilder {
        private String category;
        private Integer score;
        private AssessmentResult assessmentResult;

        public CategoryScoreBuilder category(String v) { this.category = v; return this; }
        public CategoryScoreBuilder score(Integer v) { this.score = v; return this; }
        public CategoryScoreBuilder assessmentResult(AssessmentResult v) { this.assessmentResult = v; return this; }

        public CategoryScore build() {
            CategoryScore c = new CategoryScore();
            c.category = this.category; c.score = this.score;
            c.assessmentResult = this.assessmentResult;
            return c;
        }
    }
}
