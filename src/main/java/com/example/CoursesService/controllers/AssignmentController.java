package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.assignment.requests.CreateAssignmentRequest;
import com.example.CoursesService.dto.assignment.requests.UpdateAssignmentRequest;
import com.example.CoursesService.dto.assignment.responses.AssignmentResponse;
import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.entities.Assignment;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Lesson;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.AssignmentService;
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
@RequestMapping("/courses/{courseId}/modules/{moduleId}/lessons/{lessonId}/assignments")
@RequiredArgsConstructor
public class AssignmentController {
    private final AssignmentService assignmentService;
    private final LessonService lessonService;
    private final ModuleService moduleService;
    private final CourseService courseService;
    private final UserService userService;

    /**
     * Список заданий урока.
     */
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<AssignmentResponse>> getAssignments(@PathVariable UUID courseId,
                                                                   @PathVariable UUID moduleId,
                                                                   @PathVariable UUID lessonId) {
        ensureLessonBelongs(courseId, moduleId, lessonId);
        List<AssignmentResponse> response = assignmentService.getByLesson(lessonId).stream()
                .map(AssignmentResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Создание задания. Только владелец-преподаватель курса или ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<AssignmentResponse> createAssignment(
            @PathVariable UUID courseId,
            @PathVariable UUID moduleId,
            @PathVariable UUID lessonId,
            @Valid @RequestBody CreateAssignmentRequest request) {

        ensureCourseOwnerOrAdmin(courseId);
        ensureLessonBelongs(courseId, moduleId, lessonId);

        Assignment assignment = assignmentService.createAssignment(
                lessonId, request.title(), request.description(), request.dueDate(), request.maxScore());
        return ResponseEntity.status(HttpStatus.CREATED).body(AssignmentResponse.from(assignment));
    }

    /**
     * Задание по id.
     */
    @GetMapping("/{assignmentId}")
    @Transactional(readOnly = true)
    public ResponseEntity<AssignmentResponse> getAssignment(@PathVariable UUID courseId,
                                                            @PathVariable UUID moduleId,
                                                            @PathVariable UUID lessonId,
                                                            @PathVariable UUID assignmentId) {
        ensureLessonBelongs(courseId, moduleId, lessonId);
        Assignment assignment = assignmentService.getById(assignmentId);
        ensureAssignmentBelongsToLesson(assignment, lessonId);
        return ResponseEntity.ok(AssignmentResponse.from(assignment));
    }

    /**
     * Обновление задания. Только владелец-преподаватель курса или ADMIN.
     */
    @PutMapping("/{assignmentId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<AssignmentResponse> updateAssignment(
            @PathVariable UUID courseId,
            @PathVariable UUID moduleId,
            @PathVariable UUID lessonId,
            @PathVariable UUID assignmentId,
            @Valid @RequestBody UpdateAssignmentRequest request) {

        ensureCourseOwnerOrAdmin(courseId);
        ensureLessonBelongs(courseId, moduleId, lessonId);

        Assignment assignment = assignmentService.getById(assignmentId);
        ensureAssignmentBelongsToLesson(assignment, lessonId);

        Assignment updated = assignmentService.updateAssignment(
                assignmentId, request.title(), request.description(), request.dueDate(), request.maxScore());
        return ResponseEntity.ok(AssignmentResponse.from(updated));
    }

    /**
     * Удаление задания. Только владелец-преподаватель курса или ADMIN.
     */
    @DeleteMapping("/{assignmentId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> deleteAssignment(
            @PathVariable UUID courseId,
            @PathVariable UUID moduleId,
            @PathVariable UUID lessonId,
            @PathVariable UUID assignmentId) {

        ensureCourseOwnerOrAdmin(courseId);
        ensureLessonBelongs(courseId, moduleId, lessonId);

        Assignment assignment = assignmentService.getById(assignmentId);
        ensureAssignmentBelongsToLesson(assignment, lessonId);

        assignmentService.deleteAssignment(assignmentId);
        return ResponseEntity.ok(new DefaultSuccessResponse("Задание удалено"));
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

    private void ensureLessonBelongs(UUID courseId, UUID moduleId, UUID lessonId) {
        Module module = moduleService.getById(moduleId);
        if (!module.getCourse().getId().equals(courseId)) {
            throw new InvalidOperationException(
                    "Модуль id=" + moduleId + " не принадлежит курсу id=" + courseId);
        }
        Lesson lesson = lessonService.getById(lessonId);
        if (!lesson.getModule().getId().equals(moduleId)) {
            throw new InvalidOperationException(
                    "Урок id=" + lessonId + " не принадлежит модулю id=" + moduleId);
        }
    }

    private void ensureAssignmentBelongsToLesson(Assignment assignment, UUID lessonId) {
        if (!assignment.getLesson().getId().equals(lessonId)) {
            throw new InvalidOperationException(
                    "Задание id=" + assignment.getId() + " не принадлежит уроку id=" + lessonId);
        }
    }
}