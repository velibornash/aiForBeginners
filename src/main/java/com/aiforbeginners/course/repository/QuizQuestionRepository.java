package com.aiforbeginners.course.repository;

import com.aiforbeginners.course.model.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    List<QuizQuestion> findAllByOrderBySortOrderAsc();
}
