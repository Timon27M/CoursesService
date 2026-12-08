package com.example.CoursesService.dto.course.requests;

import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdateCourseRequest(
        @Size(max = 255, message = "title не должен превышать 255 символов")
        String title,

        @Size(max = 5000, message = "description не должен превышать 5000 символов")
        String description,

        Set<String> tagNames
) {}