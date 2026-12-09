package com.aiforbeginners.course.repository;

import com.aiforbeginners.course.model.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UserProgressRepository extends JpaRepository<UserProgress, Long> {
    Optional<UserProgress> findByUserIdAndLessonId(Long userId, Long lessonId);
    List<UserProgress> findByUserId(Long userId);
    long countByUserIdAndCompletedTrue(Long userId);
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
    @Modifying
    @Transactional
    void deleteByLessonId(Long lessonId);
}
