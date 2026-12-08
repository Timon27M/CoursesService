package com.example.CoursesService.dto.lesson.responses;

import com.example.CoursesService.entities.Lesson;

import java.time.LocalDateTime;
import java.util.UUID;

public record LessonResponse(
        UUID id,
        UUID moduleId,
        UUID courseId,
        String title,
        String content,
        String videoUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static LessonResponse from(Lesson lesson) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getModule().getId(),
                lesson.getModule().getCourse().getId(),
                lesson.getTitle(),
                lesson.getContent(),
                lesson.getVideoUrl(),
                lesson.getCreatedAt(),
                lesson.getUpdatedAt()
        );
    }
}