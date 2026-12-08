package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.quiz.requests.TakeQuizRequest;
import com.example.CoursesService.dto.quiz.responses.QuizSubmissionResponse;
import com.example.CoursesService.entities.Quiz;
import com.example.CoursesService.entities.QuizSubmission;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.CourseService;
import com.example.CoursesService.services.ModuleService;
import com.example.CoursesService.services.QuizService;
import com.example.CoursesService.services.QuizTakingService;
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
@RequestMapping("/courses/{courseId}/modules/{moduleId}/quiz")
@RequiredArgsConstructor
public class QuizTakingController {
    private final QuizTakingService quizTakingService;
    private final QuizService quizService;
    private final ModuleService moduleService;
    private final CourseService courseService;
    private final UserService userService;

    /**
     * Прохождение теста текущим студентом.
     * studentId берётся из JWT.
     */
    @PostMapping("/take")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<QuizSubmissionResponse> takeQuiz(@PathVariable UUID courseId,
                                                           @PathVariable UUID moduleId,
                                                           @Valid @RequestBody TakeQuizRequest request) {
        ensureModuleBelongsToCourse(moduleId, courseId);

        Quiz quiz = quizService.getByModule(moduleId);
        User current = userService.getCurrentUserById();

        QuizSubmission submission = quizTakingService.takeQuiz(
                current.getUserId(), quiz.getId(), request.answers());
        return ResponseEntity.status(HttpStatus.CREATED).body(QuizSubmissionResponse.from(submission));
    }

    /**
     * Результаты по тесту (для преподавателя).
     * Доступно владельцу-преподавателю курса или ADMIN.
     */
    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<QuizSubmissionResponse>> getResults(@PathVariable UUID courseId,
                                                                   @PathVariable UUID moduleId) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);

        Quiz quiz = quizService.getByModule(moduleId);
        List<QuizSubmissionResponse> response = quizTakingService.getResultsByQuiz(quiz.getId()).stream()
                .map(QuizSubmissionResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Свои результаты по тесту (для студента).
     */
    @GetMapping("/my-results")
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<QuizSubmissionResponse>> getMyResults(@PathVariable UUID courseId,
                                                                     @PathVariable UUID moduleId) {
        ensureModuleBelongsToCourse(moduleId, courseId);

        Quiz quiz = quizService.getByModule(moduleId);
        User current = userService.getCurrentUserById();

        List<QuizSubmissionResponse> response = quizTakingService
                .getResultsByQuizAndStudent(quiz.getId(), current.getUserId()).stream()
                .map(QuizSubmissionResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    // ======================== helpers ========================

    private void ensureCourseOwnerOrAdmin(UUID courseId) {
        User current = userService.getCurrentUserById();
        if (current.getUserRole() == UserRole.ADMIN) {
            return;
        }
        var course = courseService.getById(courseId);
        if (!course.getTeacher().getUserId().equals(current.getUserId())) {
            throw new InvalidOperationException(
                    "Пользователь id=" + current.getUserId()
                            + " не является владельцем курса id=" + courseId);
        }
    }

    private void ensureModuleBelongsToCourse(UUID moduleId, UUID courseId) {
        var module = moduleService.getById(moduleId);
        if (!module.getCourse().getId().equals(courseId)) {
            throw new InvalidOperationException(
                    "Модуль id=" + moduleId + " не принадлежит курсу id=" + courseId);
        }
    }
}