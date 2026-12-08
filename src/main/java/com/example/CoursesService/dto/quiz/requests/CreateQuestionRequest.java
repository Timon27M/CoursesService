package com.example.CoursesService.dto.quiz.requests;

import com.example.CoursesService.enums.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateQuestionRequest(
        @NotBlank(message = "Поле text обязательно")
        @Size(max = 2000, message = "text не должен превышать 2000 символов")
        String text,

        @NotNull(message = "Поле type обязательно")
        QuestionType type
) {}