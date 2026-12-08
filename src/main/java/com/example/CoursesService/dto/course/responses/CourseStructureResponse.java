package com.example.CoursesService.dto.course.responses;

import com.example.CoursesService.entities.Course;

import java.util.List;
import java.util.UUID;

public record CourseStructureResponse(
        UUID id,
        String title,
        String description,
        String categoryName,
        String teacherName,
        List<ModuleDto> modules
) {
    public record ModuleDto(
            UUID id,
            String title,
            String description,
            Integer orderIndex,
            List<LessonDto> lessons
    ) {}

    public record LessonDto(
            UUID id,
            String title,
            String content,
            String videoUrl
    ) {}

    public static CourseStructureResponse from(Course course) {
        List<ModuleDto> modules = course.getModules().stream()
                .sorted((a, b) -> Integer.compare(
                        a.getOrderIndex() == null ? 0 : a.getOrderIndex(),
                        b.getOrderIndex() == null ? 0 : b.getOrderIndex()))
                .map(m -> new ModuleDto(
                        m.getId(),
                        m.getTitle(),
                        m.getDescription(),
                        m.getOrderIndex(),
                        m.getLessons().stream()
                                .map(l -> new LessonDto(l.getId(), l.getTitle(), l.getContent(), l.getVideoUrl()))
                                .toList()
                ))
                .toList();

        return new CourseStructureResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getCategory().getName(),
                course.getTeacher().getName(),
                modules
        );
    }
}