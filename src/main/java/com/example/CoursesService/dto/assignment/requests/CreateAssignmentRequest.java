package com.example.CoursesService.dto.assignment.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateAssignmentRequest(
        @NotBlank(message = "Поле title обязательно")
        @Size(max = 255, message = "title не должен превышать 255 символов")
        String title,

        @Size(max = 10000, message = "description не должен превышать 10000 символов")
        String description,

        LocalDateTime dueDate,

        @PositiveOrZero(message = "maxScore должен быть неотрицательным")
        Integer maxScore
) {}