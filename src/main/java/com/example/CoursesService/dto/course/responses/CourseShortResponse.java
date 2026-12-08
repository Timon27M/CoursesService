package com.example.CoursesService.dto.course.responses;

import com.example.CoursesService.entities.Course;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record CourseShortResponse(
        UUID id,
        String title,
        String description,
        UUID categoryId,
        String categoryName,
        UUID teacherId,
        String teacherName,
        Set<String> tags,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CourseShortResponse from(Course course) {
        return new CourseShortResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getCategory().getId(),
                course.getCategory().getName(),
                course.getTeacher().getUserId(),
                course.getTeacher().getName(),
                course.getTags().stream().map(t -> t.getName()).collect(Collectors.toSet()),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }
}