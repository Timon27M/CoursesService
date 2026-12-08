package com.example.CoursesService.dto.course.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record CreateCourseRequest(
        @NotBlank(message = "Поле title обязательно")
        @Size(max = 255, message = "title не должен превышать 255 символов")
        String title,

        @Size(max = 5000, message = "description не должен превышать 5000 символов")
        String description,

        @NotNull(message = "Поле categoryId обязательно")
        UUID categoryId,

        Set<String> tagNames
) {}