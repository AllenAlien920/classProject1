package com.exam.controller;

import com.exam.model.Exam;
import com.exam.repo.ExamRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
public class DebugController {
    private final ExamRepository examRepository;

    public DebugController(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    @GetMapping("/exam-names-hex")
    public List<Map<String, Object>> examNamesHex() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Exam e : examRepository.findAll()) {
            String name = e.getName();
            byte[] bytes = name == null ? new byte[0] : name.getBytes(StandardCharsets.UTF_8);
            Map<String, Object> m = new HashMap<>();
            m.put("examId", e.getExamId());
            m.put("name", name);
            m.put("hex", bytesToHex(bytes));
            out.add(m);
        }
        return out;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02X", b));
        return sb.toString();
    }
}
