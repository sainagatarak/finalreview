package com.careerpath.backend.service;

import com.careerpath.backend.dto.AssessmentResultResponse;
import com.careerpath.backend.dto.AssessmentSubmission;
import com.careerpath.backend.dto.QuestionRequest;
import com.careerpath.backend.entity.*;
import com.careerpath.backend.repository.AssessmentResultRepository;
import com.careerpath.backend.repository.QuestionRepository;
import com.careerpath.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AssessmentService {

    private final QuestionRepository questionRepository;
    private final AssessmentResultRepository assessmentResultRepository;
    private final UserRepository userRepository;

    private static final Map<String, String> CAREER_RECOMMENDATIONS = Map.of(
        "Logic", "Software Engineering, Data Science, Systems Architecture — You excel at structured thinking and problem solving.",
        "Creativity", "UX/UI Design, Product Design, Creative Direction — Your creative thinking opens doors in design and innovation.",
        "Empathy", "Healthcare, Counseling, Social Work, Human Resources — Your empathy makes you ideal for people-oriented careers.",
        "Leadership", "Management, Entrepreneurship, Consulting — Your leadership qualities suit executive and advisory roles.",
        "Technical", "DevOps, Cybersecurity, Cloud Engineering, Hardware Engineering — Your technical depth fits infrastructure and engineering roles.",
        "Communication", "Marketing, Public Relations, Teaching, Content Strategy — Your communication skills shine in outreach and education."
    );

    public AssessmentService(QuestionRepository questionRepository,
                             AssessmentResultRepository assessmentResultRepository,
                             UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.assessmentResultRepository = assessmentResultRepository;
        this.userRepository = userRepository;
    }

    public List<Question> getAllQuestions() { return questionRepository.findAll(); }

    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + id));
    }

    public Question createQuestion(QuestionRequest request) {
        Question question = Question.builder()
                .questionText(request.getQuestionText()).optionA(request.getOptionA())
                .optionB(request.getOptionB()).optionC(request.getOptionC())
                .optionD(request.getOptionD()).correctAnswer(request.getCorrectAnswer())
                .category(request.getCategory()).weightage(request.getWeightage()).build();
        return questionRepository.save(question);
    }

    public Question updateQuestion(Long id, QuestionRequest request) {
        Question question = getQuestionById(id);
        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA()); question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC()); question.setOptionD(request.getOptionD());
        question.setCorrectAnswer(request.getCorrectAnswer());
        question.setCategory(request.getCategory()); question.setWeightage(request.getWeightage());
        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) { questionRepository.deleteById(id); }

    @Transactional
    public AssessmentResultResponse submitAssessment(Long userId, AssessmentSubmission submission) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Integer> categoryScores = new HashMap<>();
        int totalScore = 0;

        for (Map.Entry<Long, String> entry : submission.getAnswers().entrySet()) {
            Question question = questionRepository.findById(entry.getKey())
                    .orElseThrow(() -> new RuntimeException("Question not found: " + entry.getKey()));

            if (question.getCorrectAnswer().equalsIgnoreCase(entry.getValue())) {
                int score = question.getWeightage();
                totalScore += score;
                categoryScores.merge(question.getCategory(), score, Integer::sum);
            }
        }

        String topCategory = categoryScores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse("General");

        String recommendation = CAREER_RECOMMENDATIONS.getOrDefault(topCategory,
                "Explore various career paths — you have a balanced skill set across multiple areas!");

        AssessmentResult result = AssessmentResult.builder()
                .user(user).totalScore(totalScore)
                .topCategory(topCategory).recommendation(recommendation).build();

        List<CategoryScore> scores = categoryScores.entrySet().stream()
                .map(e -> CategoryScore.builder()
                        .category(e.getKey()).score(e.getValue())
                        .assessmentResult(result).build())
                .collect(Collectors.toList());

        result.setCategoryScores(scores);
        assessmentResultRepository.save(result);

        return AssessmentResultResponse.builder()
                .resultId(result.getId()).totalScore(totalScore)
                .topCategory(topCategory).recommendation(recommendation)
                .categoryScores(categoryScores).takenAt(result.getTakenAt()).build();
    }

    public List<AssessmentResultResponse> getResultsForUser(Long userId) {
        return assessmentResultRepository.findByUserIdOrderByTakenAtDesc(userId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public AssessmentResultResponse getResultById(Long resultId) {
        AssessmentResult result = assessmentResultRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Result not found"));
        return toResponse(result);
    }

    private AssessmentResultResponse toResponse(AssessmentResult result) {
        Map<String, Integer> scores = result.getCategoryScores().stream()
                .collect(Collectors.toMap(CategoryScore::getCategory, CategoryScore::getScore));
        return AssessmentResultResponse.builder()
                .resultId(result.getId()).totalScore(result.getTotalScore())
                .topCategory(result.getTopCategory()).recommendation(result.getRecommendation())
                .categoryScores(scores).takenAt(result.getTakenAt()).build();
    }
}
