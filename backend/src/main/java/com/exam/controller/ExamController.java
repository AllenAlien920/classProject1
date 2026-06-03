package com.exam.controller;

import com.exam.model.Exam;
import com.exam.model.Score;
import com.exam.repo.ExamRepository;
import com.exam.repo.ScoreRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ExamController {
    private final ExamRepository examRepository;
    private final ScoreRepository scoreRepository;

    public ExamController(ExamRepository examRepository, ScoreRepository scoreRepository) {
        this.examRepository = examRepository;
        this.scoreRepository = scoreRepository;
    }

    @GetMapping("/exams")
    public List<Exam> listExams() { return examRepository.findAll(); }

    @PostMapping("/submit")
    public Object submit(@RequestBody Score score) {
        Score s = scoreRepository.save(score);
        return s;
    }
}
