package com.aiforbeginners.course.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ai_quiz_questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(nullable = false)
    private String optionA;

    @Column(nullable = false)
    private String optionB;

    @Column(nullable = false)
    private String optionC;

    private String optionD;          // optional

    @Column(nullable = false, length = 1)
    private String correctAnswer;    // "A", "B", "C" or "D"

    private int sortOrder;
}
