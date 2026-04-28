package com.careerpath.backend.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class AssessmentResultResponse {
    private Long resultId;
    private Integer totalScore;
    private String topCategory;
    private String recommendation;
    private Map<String, Integer> categoryScores;
    private LocalDateTime takenAt;

    public AssessmentResultResponse() {}

    public Long getResultId() { return resultId; }
    public Integer getTotalScore() { return totalScore; }
    public String getTopCategory() { return topCategory; }
    public String getRecommendation() { return recommendation; }
    public Map<String, Integer> getCategoryScores() { return categoryScores; }
    public LocalDateTime getTakenAt() { return takenAt; }

    public static AssessmentResultResponseBuilder builder() { return new AssessmentResultResponseBuilder(); }

    public static class AssessmentResultResponseBuilder {
        private Long resultId;
        private Integer totalScore;
        private String topCategory, recommendation;
        private Map<String, Integer> categoryScores;
        private LocalDateTime takenAt;

        public AssessmentResultResponseBuilder resultId(Long v) { this.resultId = v; return this; }
        public AssessmentResultResponseBuilder totalScore(Integer v) { this.totalScore = v; return this; }
        public AssessmentResultResponseBuilder topCategory(String v) { this.topCategory = v; return this; }
        public AssessmentResultResponseBuilder recommendation(String v) { this.recommendation = v; return this; }
        public AssessmentResultResponseBuilder categoryScores(Map<String, Integer> v) { this.categoryScores = v; return this; }
        public AssessmentResultResponseBuilder takenAt(LocalDateTime v) { this.takenAt = v; return this; }

        public AssessmentResultResponse build() {
            AssessmentResultResponse r = new AssessmentResultResponse();
            r.resultId = this.resultId; r.totalScore = this.totalScore;
            r.topCategory = this.topCategory; r.recommendation = this.recommendation;
            r.categoryScores = this.categoryScores; r.takenAt = this.takenAt;
            return r;
        }
    }
}
