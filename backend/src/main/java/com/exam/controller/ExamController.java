package com.exam.controller;

import com.exam.model.Exam;
import com.exam.model.Question;
import com.exam.model.Score;
import com.exam.repo.ExamRepository;
import com.exam.repo.ScoreRepository;
import com.exam.repo.QuestionRepository;
import com.exam.repo.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ExamController {
    private final ExamRepository examRepository;
    private final ScoreRepository scoreRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public ExamController(ExamRepository examRepository, ScoreRepository scoreRepository,
                          QuestionRepository questionRepository, UserRepository userRepository,
                          ObjectMapper objectMapper) {
        this.examRepository = examRepository;
        this.scoreRepository = scoreRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/exams")
    public List<Exam> listExams() { return examRepository.findAll(); }

    @GetMapping("/exams/{id}/questions")
    public List<?> getExamQuestions(@PathVariable Long id) {
        return questionRepository.findByExamId(id);
    }

    @PostMapping("/exams")
    public Exam createExam(@RequestBody Exam exam) {
        return examRepository.save(exam);
    }

    @Transactional
    @DeleteMapping("/exams/{id}")
    public Map<String, Object> deleteExam(@PathVariable Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "exam not found"));
        questionRepository.deleteByExamId(id);
        scoreRepository.deleteByExamId(id);
        examRepository.delete(exam);
        return Map.of("status", "ok", "examId", id);
    }

    @GetMapping("/exams/{id}/scores")
    public List<Map<String, Object>> getExamScores(@PathVariable Long id) {
        if (!examRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "exam not found");
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Score s : scoreRepository.findByExamId(id)) {
            String username = userRepository.findById(s.getUserId())
                    .map(u -> u.getUsername())
                    .orElse("用户#" + s.getUserId());
            rows.add(Map.of(
                    "scoreId", s.getScoreId(),
                    "userId", s.getUserId(),
                    "username", username,
                    "examId", s.getExamId(),
                    "score", s.getScore() == null ? 0 : s.getScore()
            ));
        }
        return rows;
    }

    @PostMapping("/questions")
    public Object createQuestion(@RequestBody Question question) {
        return questionRepository.save(question);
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
                    int maxScore = q.getScore() == null ? 0 : q.getScore();
                    int sc = 0;
                    if (q.getAnswer() != null && q.getAnswer().equals(userAns)) sc = maxScore;
                    java.util.Map<String, Object> d = new java.util.HashMap<>();
                    d.put("questionId", q.getQuestionId());
                    d.put("content", q.getContent());
                    d.put("userAnswer", userAns == null ? "" : userAns);
                    d.put("correctAnswer", q.getAnswer());
                    d.put("maxScore", maxScore);
                    d.put("score", sc);
                    details.add(d);
                });
            }

            for (java.util.Map<String, Object> d : details) total += (Integer) d.get("score");

            Score s = new Score();
            s.setUserId(userId);
            s.setExamId(examId);
            s.setScore(total);
            try {
                s.setDetailsJson(objectMapper.writeValueAsString(details));
            } catch (Exception ignored) {
                s.setDetailsJson("[]");
            }
            scoreRepository.save(s);

            return java.util.Map.of("total", total, "details", details, "scoreId", s.getScoreId());
        } catch (Exception ex) {
            return java.util.Map.of("error", ex.getMessage());
        }
    }
}
