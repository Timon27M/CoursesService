package com.example.CoursesService.exceptions;

import java.util.UUID;

public class LessonNotFoundException extends NotFoundException {
  public LessonNotFoundException(UUID id) {
    super("Урок с id=" + id + " не найден");
  }
}