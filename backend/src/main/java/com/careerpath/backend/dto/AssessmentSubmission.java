package com.careerpath.backend.dto;

import java.util.Map;

public class AssessmentSubmission {
    private Map<Long, String> answers;

    public Map<Long, String> getAnswers() { return answers; }
    public void setAnswers(Map<Long, String> answers) { this.answers = answers; }
}
