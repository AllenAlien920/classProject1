package com.exam.controller;

import com.exam.model.Score;
import com.exam.repo.ExamRepository;
import com.exam.repo.ScoreRepository;
import com.exam.repo.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {
    private final ScoreRepository scoreRepository;
    private final UserRepository userRepository;
    private final ExamRepository examRepository;
    private final ObjectMapper objectMapper;

    public ScoreController(ScoreRepository scoreRepository, UserRepository userRepository,
                           ExamRepository examRepository, ObjectMapper objectMapper) {
        this.scoreRepository = scoreRepository;
        this.userRepository = userRepository;
        this.examRepository = examRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public List<Map<String, Object>> listAllScores() {
        return scoreRepository.findAll().stream()
                .sorted(Comparator.comparing(Score::getSubmittedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toScoreView)
                .toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> getScore(@PathVariable Long id) {
        Score s = scoreRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "score not found"));
        return toScoreView(s);
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateScore(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Score s = scoreRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "score not found"));

        if (body.containsKey("details")) {
            List<Map<String, Object>> details = castDetails(body.get("details"));
            int total = 0;
            for (Map<String, Object> d : details) {
                Object sc = d.get("score");
                total += sc == null ? 0 : Integer.parseInt(sc.toString());
            }
            try {
                s.setDetailsJson(objectMapper.writeValueAsString(details));
            } catch (Exception ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid details");
            }
            s.setScore(total);
        } else if (body.get("score") != null) {
            s.setScore(Integer.parseInt(body.get("score").toString()));
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "score or details required");
        }

        return toScoreView(scoreRepository.save(s));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteScore(@PathVariable Long id) {
        Score s = scoreRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "score not found"));
        scoreRepository.delete(s);
        return Map.of("status", "ok", "scoreId", id);
    }

    private Map<String, Object> toScoreView(Score s) {
        String username = userRepository.findById(s.getUserId())
                .map(u -> u.getUsername())
                .orElse("用户#" + s.getUserId());
        String examName = examRepository.findById(s.getExamId())
                .map(e -> e.getName())
                .orElse("考试#" + s.getExamId());

        Map<String, Object> view = new LinkedHashMap<>();
        view.put("scoreId", s.getScoreId());
        view.put("userId", s.getUserId());
        view.put("username", username);
        view.put("examId", s.getExamId());
        view.put("examName", examName);
        view.put("score", s.getScore() == null ? 0 : s.getScore());
        view.put("submittedAt", s.getSubmittedAt());
        view.put("details", parseDetails(s.getDetailsJson()));
        return view;
    }

    private List<Map<String, Object>> parseDetails(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception ex) {
            return List.of();
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castDetails(Object raw) {
        if (!(raw instanceof List<?> list)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "details must be an array");
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object item : list) {
            if (item instanceof Map<?, ?> m) {
                out.add((Map<String, Object>) m);
            }
        }
        return out;
    }
}
