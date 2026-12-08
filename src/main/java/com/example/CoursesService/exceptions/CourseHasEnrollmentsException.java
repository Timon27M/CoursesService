package com.example.CoursesService.exceptions;

import java.util.UUID;

public class CourseHasEnrollmentsException extends InvalidOperationException {
    public CourseHasEnrollmentsException(UUID courseId, long enrollmentsCount) {
        super("Нельзя удалить курс id=" + courseId
                + ": на него записано студентов (" + enrollmentsCount + "). "
                + "Сначала отпишите студентов или архивируйте курс.");
    }
}
