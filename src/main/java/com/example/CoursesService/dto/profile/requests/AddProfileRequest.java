package com.example.CoursesService.dto.profile.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record AddProfileRequest(
        @NotBlank(message = "Поле bio обязательно")
        @Size(max = 2000, message = "bio не должен превышать 2000 символов")
        String bio,

        @URL
        @NotBlank(message = "Поле avatarUrl обязательно")
        @Size(max = 500, message = "avatarUrl не должен превышать 500 символов")
        String avatarUrl
) {}
