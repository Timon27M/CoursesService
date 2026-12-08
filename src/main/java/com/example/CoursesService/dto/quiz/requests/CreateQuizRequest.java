package com.example.CoursesService.dto.quiz.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateQuizRequest(
        @NotBlank(message = "Поле title обязательно")
        @Size(max = 255, message = "title не должен превышать 255 символов")
        String title,

        @Positive(message = "timeLimit должен быть положительным")
        Integer timeLimit
) {}