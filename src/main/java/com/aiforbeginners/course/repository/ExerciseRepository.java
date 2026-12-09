package com.aiforbeginners.course.repository;

import com.aiforbeginners.course.model.Exercise;
import com.aiforbeginners.course.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findByLessonOrderBySortOrderAsc(Lesson lesson);
    List<Exercise> findByLessonIdOrderBySortOrderAsc(Long lessonId);
    void deleteByLessonId(Long lessonId);
}
