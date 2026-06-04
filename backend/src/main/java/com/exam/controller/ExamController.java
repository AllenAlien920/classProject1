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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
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
        requireExamActive(id);
        return questionRepository.findByExamId(id);
    }

    @PostMapping("/exams")
    public Exam createExam(@RequestBody Exam exam) {
        return examRepository.save(exam);
    }

    @PutMapping("/exams/{id}")
    public Exam updateExam(@PathVariable Long id, @RequestBody Exam body) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "exam not found"));
        if (body.getName() != null && !body.getName().isBlank()) {
            exam.setName(body.getName().trim());
        }
        if (body.getStartTime() != null) {
            exam.setStartTime(body.getStartTime());
        }
        if (body.getEndTime() != null) {
            exam.setEndTime(body.getEndTime());
        }
        if (exam.getStartTime() != null && exam.getEndTime() != null
                && !exam.getEndTime().isAfter(exam.getStartTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "end time must be after start time");
        }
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
        scoreRepository.findByExamId(id).stream()
                .sorted(Comparator.comparing(Score::getSubmittedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .forEach(s -> rows.add(toScoreSummary(s)));
        return rows;
    }

    @PostMapping("/questions")
    public Object createQuestion(@RequestBody Question question) {
        return questionRepository.save(question);
    }

    @PostMapping("/submitAnswers")
    public Object submitAnswers(@RequestBody java.util.Map<String, Object> payload) {
        // payload: { examId:Long, userId:Long, answers: {questionId: "A"} }
        Long examId = payload.get("examId") == null ? null : Long.valueOf(payload.get("examId").toString());
        if (examId != null) {
            requireExamSubmittable(examId);
        }
        try {
            Long userId = payload.get("userId") == null ? null : Long.valueOf(payload.get("userId").toString());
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
            s.setSubmittedAt(LocalDateTime.now());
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

    private Map<String, Object> toScoreSummary(Score s) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("scoreId", s.getScoreId());
        row.put("userId", s.getUserId());
        row.put("username", userRepository.findById(s.getUserId())
                .map(u -> u.getUsername())
                .orElse("用户#" + s.getUserId()));
        row.put("examId", s.getExamId());
        row.put("examName", examRepository.findById(s.getExamId())
                .map(Exam::getName)
                .orElse("考试#" + s.getExamId()));
        row.put("score", s.getScore() == null ? 0 : s.getScore());
        row.put("submittedAt", s.getSubmittedAt());
        return row;
    }

    private void requireExamActive(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "exam not found"));
        LocalDateTime now = LocalDateTime.now();
        if (exam.getStartTime() != null && now.isBefore(exam.getStartTime())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "考试尚未开始");
        }
        if (exam.getEndTime() != null && !now.isBefore(exam.getEndTime())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "考试已结束");
        }
    }

    /** 允许答题中自动提交，结束后 30 秒内仍可提交 */
    private void requireExamSubmittable(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "exam not found"));
        LocalDateTime now = LocalDateTime.now();
        if (exam.getStartTime() != null && now.isBefore(exam.getStartTime())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "考试尚未开始");
        }
        if (exam.getEndTime() != null && now.isAfter(exam.getEndTime().plusSeconds(30))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "考试已结束");
        }
    }
}
