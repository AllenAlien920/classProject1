package com.exam.repo;

import com.exam.model.Score;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {
    List<Score> findByUserId(Long userId);
    List<Score> findByExamId(Long examId);
    void deleteByExamId(Long examId);
}
