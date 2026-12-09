package com.aiforbeginners.course.repository;

import com.aiforbeginners.course.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUserIdOrderByAttemptedAtDesc(Long userId);
    Optional<QuizAttempt> findByCertificateCode(String certificateCode);
    Optional<QuizAttempt> findFirstByUserIdAndPassedTrueOrderByAttemptedAtDesc(Long userId);
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
