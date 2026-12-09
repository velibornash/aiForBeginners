package com.aiforbeginners.course.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ai_lessons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;          // HTML / Markdown content

    private String imagePath;        // relative path to uploaded image

    private int sortOrder;

    private String scenarioTitle;

    @Column(columnDefinition = "TEXT")
    private String scenarioDescription;

    @Column(columnDefinition = "TEXT")
    private String scenarioCompletePositive;

    @Column(columnDefinition = "TEXT")
    private String scenarioCompleteNegative;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id")
    private Section section;
}
