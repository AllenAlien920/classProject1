package com.exam.controller;

import com.exam.model.Exam;
import com.exam.model.Score;
import com.exam.repo.ExamRepository;
import com.exam.repo.ScoreRepository;
import com.exam.repo.QuestionRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ExamController {
    private final ExamRepository examRepository;
    private final ScoreRepository scoreRepository;
    private final QuestionRepository questionRepository;

    public ExamController(ExamRepository examRepository, ScoreRepository scoreRepository, QuestionRepository questionRepository) {
        this.examRepository = examRepository;
        this.scoreRepository = scoreRepository;
        this.questionRepository = questionRepository;
    }

    @GetMapping("/exams")
    public List<Exam> listExams() { return examRepository.findAll(); }

    @GetMapping("/exams/{id}/questions")
    public List<?> getExamQuestions(@PathVariable Long id) {
        // For scaffold, return all questions. In a full impl, filter by exam-paper mapping.
        return questionRepository.findAll();
    }

    @PostMapping("/submitAnswers")
    public Object submitAnswers(@RequestBody java.util.Map<String, Object> payload) {
        // payload: { examId:Long, userId:Long, answers: {questionId: "A"} }
        try {
            Long userId = payload.get("userId") == null ? null : Long.valueOf(payload.get("userId").toString());
            Long examId = payload.get("examId") == null ? null : Long.valueOf(payload.get("examId").toString());
            java.util.Map<String, String> answers = (java.util.Map<String, String>) payload.get("answers");

            int total = 0;
            java.util.List<java.util.Map<String, Object>> details = new java.util.ArrayList<>();

            for (String qidStr : answers.keySet()) {
                Long qid = Long.valueOf(qidStr);
                String userAns = answers.get(qidStr);
                questionRepository.findById(qid).ifPresent(q -> {
                    int sc = 0;
                    if (q.getAnswer() != null && q.getAnswer().equals(userAns)) sc = q.getScore() == null ? 0 : q.getScore();
                    java.util.Map<String, Object> d = new java.util.HashMap<>();
                    d.put("questionId", q.getQuestionId());
                    d.put("score", sc);
                    d.put("correctAnswer", q.getAnswer());
                    details.add(d);
                });
            }

            for (java.util.Map<String, Object> d : details) total += (Integer) d.get("score");

            Score s = new Score();
            s.setUserId(userId);
            s.setExamId(examId);
            s.setScore(total);
            scoreRepository.save(s);

            return java.util.Map.of("total", total, "details", details, "scoreId", s.getScoreId());
        } catch (Exception ex) {
            return java.util.Map.of("error", ex.getMessage());
        }
    }
}
