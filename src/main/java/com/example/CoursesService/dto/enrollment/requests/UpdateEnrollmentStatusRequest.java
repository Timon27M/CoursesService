package com.example.CoursesService.dto.enrollment.requests;

import com.example.CoursesService.enums.EnrollmentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateEnrollmentStatusRequest(
        @NotNull(message = "Поле status обязательно")
        EnrollmentStatus status
) {}