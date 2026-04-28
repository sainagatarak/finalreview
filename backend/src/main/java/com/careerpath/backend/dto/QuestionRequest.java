package com.careerpath.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class QuestionRequest {
    @NotBlank(message = "Question text is required")
    private String questionText;
    @NotBlank(message = "Option A is required")
    private String optionA;
    @NotBlank(message = "Option B is required")
    private String optionB;
    @NotBlank(message = "Option C is required")
    private String optionC;
    @NotBlank(message = "Option D is required")
    private String optionD;
    @NotBlank(message = "Correct answer is required")
    private String correctAnswer;
    @NotBlank(message = "Category is required")
    private String category;
    @NotNull(message = "Weightage is required")
    private Integer weightage;

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String v) { this.questionText = v; }
    public String getOptionA() { return optionA; }
    public void setOptionA(String v) { this.optionA = v; }
    public String getOptionB() { return optionB; }
    public void setOptionB(String v) { this.optionB = v; }
    public String getOptionC() { return optionC; }
    public void setOptionC(String v) { this.optionC = v; }
    public String getOptionD() { return optionD; }
    public void setOptionD(String v) { this.optionD = v; }
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String v) { this.correctAnswer = v; }
    public String getCategory() { return category; }
    public void setCategory(String v) { this.category = v; }
    public Integer getWeightage() { return weightage; }
    public void setWeightage(Integer v) { this.weightage = v; }
}
