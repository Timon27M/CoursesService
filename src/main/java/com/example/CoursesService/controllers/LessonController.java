package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.dto.lesson.requests.CreateLessonRequest;
import com.example.CoursesService.dto.lesson.requests.UpdateLessonRequest;
import com.example.CoursesService.dto.lesson.responses.LessonResponse;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Lesson;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.CourseService;
import com.example.CoursesService.services.LessonService;
import com.example.CoursesService.services.ModuleService;
import com.example.CoursesService.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/courses/{courseId}/modules/{moduleId}/lessons")
@RequiredArgsConstructor
public class LessonController {
    private final LessonService lessonService;
    private final ModuleService moduleService;
    private final CourseService courseService;
    private final UserService userService;

    /**
     * Список уроков модуля.
     */
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<LessonResponse>> getLessons(@PathVariable UUID courseId,
                                                           @PathVariable UUID moduleId) {
        ensureModuleBelongsToCourse(moduleId, courseId);
        List<LessonResponse> response = lessonService.getLessonsByModule(moduleId).stream()
                .map(LessonResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Добавление урока в модуль. Только владелец-преподаватель курса или ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<LessonResponse> addLesson(@PathVariable UUID courseId,
                                                    @PathVariable UUID moduleId,
                                                    @Valid @RequestBody CreateLessonRequest request) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);

        Lesson lesson = lessonService.addLessonToModule(
                moduleId, request.title(), request.content(), request.videoUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(LessonResponse.from(lesson));
    }

    /**
     * Урок по id.
     */
    @GetMapping("/{lessonId}")
    @Transactional(readOnly = true)
    public ResponseEntity<LessonResponse> getLesson(@PathVariable UUID courseId,
                                                    @PathVariable UUID moduleId,
                                                    @PathVariable UUID lessonId) {
        ensureModuleBelongsToCourse(moduleId, courseId);
        Lesson lesson = lessonService.getById(lessonId);
        ensureLessonBelongsToModule(lesson, moduleId);
        return ResponseEntity.ok(LessonResponse.from(lesson));
    }

    /**
     * Обновление урока. Только владелец-преподаватель курса или ADMIN.
     */
    @PutMapping("/{lessonId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<LessonResponse> updateLesson(@PathVariable UUID courseId,
                                                       @PathVariable UUID moduleId,
                                                       @PathVariable UUID lessonId,
                                                       @Valid @RequestBody UpdateLessonRequest request) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);

        Lesson lesson = lessonService.getById(lessonId);
        ensureLessonBelongsToModule(lesson, moduleId);

        Lesson updated = lessonService.updateLesson(
                lessonId, request.title(), request.content(), request.videoUrl());
        return ResponseEntity.ok(LessonResponse.from(updated));
    }

    /**
     * Удаление урока. Только владелец-преподаватель курса или ADMIN.
     */
    @DeleteMapping("/{lessonId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> deleteLesson(@PathVariable UUID courseId,
                                                               @PathVariable UUID moduleId,
                                                               @PathVariable UUID lessonId) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);

        Lesson lesson = lessonService.getById(lessonId);
        ensureLessonBelongsToModule(lesson, moduleId);

        lessonService.deleteLesson(lessonId);
        return ResponseEntity.ok(new DefaultSuccessResponse("Урок удалён"));
    }

    // ======================== helpers ========================

    private void ensureCourseOwnerOrAdmin(UUID courseId) {
        User current = userService.getCurrentUserById();
        if (current.getUserRole() == UserRole.ADMIN) {
            return;
        }
        Course course = courseService.getById(courseId);
        if (!course.getTeacher().getUserId().equals(current.getUserId())) {
            throw new InvalidOperationException(
                    "Пользователь id=" + current.getUserId()
                            + " не является владельцем курса id=" + courseId);
        }
    }

    private void ensureModuleBelongsToCourse(UUID moduleId, UUID courseId) {
        Module module = moduleService.getById(moduleId);
        if (!module.getCourse().getId().equals(courseId)) {
            throw new InvalidOperationException(
                    "Модуль id=" + moduleId + " не принадлежит курсу id=" + courseId);
        }
    }

    private void ensureLessonBelongsToModule(Lesson lesson, UUID moduleId) {
        if (!lesson.getModule().getId().equals(moduleId)) {
            throw new InvalidOperationException(
                    "Урок id=" + lesson.getId() + " не принадлежит модулю id=" + moduleId);
        }
    }
}