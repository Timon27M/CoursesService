package com.example.CoursesService.dto.module.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateModuleRequest(
        @NotBlank(message = "Поле title обязательно")
        @Size(max = 255, message = "title не должен превышать 255 символов")
        String title,

        @Size(max = 5000, message = "description не должен превышать 5000 символов")
        String description,

        @Positive(message = "orderIndex должен быть положительным")
        Integer orderIndex
) {}