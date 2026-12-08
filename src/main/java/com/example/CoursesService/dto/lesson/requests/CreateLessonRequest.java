package com.example.CoursesService.dto.lesson.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateLessonRequest(
        @NotBlank(message = "Поле title обязательно")
        @Size(max = 255, message = "title не должен превышать 255 символов")
        String title,

        @Size(max = 20000, message = "content не должен превышать 20000 символов")
        String content,

        @Size(max = 500, message = "videoUrl не должен превышать 500 символов")
        String videoUrl
) {}