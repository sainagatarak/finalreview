package com.careerpath.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(nullable = false)
    private String optionA;

    @Column(nullable = false)
    private String optionB;

    @Column(nullable = false)
    private String optionC;

    @Column(nullable = false)
    private String optionD;

    @Column(nullable = false)
    private String correctAnswer;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Integer weightage;

    public Question() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }
    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }
    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }
    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) { this.optionD = optionD; }
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getWeightage() { return weightage; }
    public void setWeightage(Integer weightage) { this.weightage = weightage; }

    public static QuestionBuilder builder() { return new QuestionBuilder(); }

    public static class QuestionBuilder {
        private String questionText, optionA, optionB, optionC, optionD, correctAnswer, category;
        private Integer weightage;

        public QuestionBuilder questionText(String v) { this.questionText = v; return this; }
        public QuestionBuilder optionA(String v) { this.optionA = v; return this; }
        public QuestionBuilder optionB(String v) { this.optionB = v; return this; }
        public QuestionBuilder optionC(String v) { this.optionC = v; return this; }
        public QuestionBuilder optionD(String v) { this.optionD = v; return this; }
        public QuestionBuilder correctAnswer(String v) { this.correctAnswer = v; return this; }
        public QuestionBuilder category(String v) { this.category = v; return this; }
        public QuestionBuilder weightage(Integer v) { this.weightage = v; return this; }

        public Question build() {
            Question q = new Question();
            q.questionText = this.questionText; q.optionA = this.optionA;
            q.optionB = this.optionB; q.optionC = this.optionC;
            q.optionD = this.optionD; q.correctAnswer = this.correctAnswer;
            q.category = this.category; q.weightage = this.weightage;
            return q;
        }
    }
}
