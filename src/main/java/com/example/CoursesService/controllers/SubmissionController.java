package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.dto.submission.requests.GradeSubmissionRequest;
import com.example.CoursesService.dto.submission.requests.SubmitAssignmentRequest;
import com.example.CoursesService.dto.submission.responses.SubmissionResponse;
import com.example.CoursesService.entities.Assignment;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Submission;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.AssignmentService;
import com.example.CoursesService.services.CourseService;
import com.example.CoursesService.services.SubmissionService;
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
@RequestMapping("/assignments/{assignmentId}/submissions")
@RequiredArgsConstructor
public class SubmissionController {
    private final SubmissionService submissionService;
    private final AssignmentService assignmentService;
    private final CourseService courseService;
    private final UserService userService;

    /**
     * Сдача решения текущим студентом.
     * studentId берётся из JWT — студент не может сдать за другого.
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<SubmissionResponse> submit(@PathVariable UUID assignmentId,
                                                     @Valid @RequestBody SubmitAssignmentRequest request) {
        User current = userService.getCurrentUserById();
        Submission submission = submissionService.submitAssignment(
                current.getUserId(), assignmentId, request.content());
        return ResponseEntity.status(HttpStatus.CREATED).body(SubmissionResponse.from(submission));
    }

    /**
     * Список решений по заданию (для преподавателя).
     * Доступно владельцу-преподавателю курса, к которому относится задание, или ADMIN.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<SubmissionResponse>> getByAssignment(@PathVariable UUID assignmentId) {
        ensureAssignmentOwnerOrAdmin(assignmentId);
        List<SubmissionResponse> response = submissionService.getByAssignment(assignmentId).stream()
                .map(SubmissionResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Оценивание решения. Доступно владельцу-преподавателю курса или ADMIN.
     */
    @PatchMapping("/{submissionId}/grade")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<SubmissionResponse> grade(@PathVariable UUID assignmentId,
                                                    @PathVariable UUID submissionId,
                                                    @Valid @RequestBody GradeSubmissionRequest request) {
        Submission submission = submissionService.getById(submissionId);
        ensureSubmissionBelongsToAssignment(submission, assignmentId);
        ensureAssignmentOwnerOrAdmin(assignmentId);

        Submission updated = submissionService.gradeSubmission(
                submissionId, request.score(), request.feedback());
        return ResponseEntity.ok(SubmissionResponse.from(updated));
    }

    /**
     * Удаление решения. Доступно владельцу-преподавателю курса или ADMIN.
     */
    @DeleteMapping("/{submissionId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> delete(@PathVariable UUID assignmentId,
                                                         @PathVariable UUID submissionId) {
        Submission submission = submissionService.getById(submissionId);
        ensureSubmissionBelongsToAssignment(submission, assignmentId);
        ensureAssignmentOwnerOrAdmin(assignmentId);

        submissionService.deleteSubmission(submissionId);
        return ResponseEntity.ok(new DefaultSuccessResponse("Решение удалено"));
    }

    // ======================== helpers ========================

    /**
     * Проверяет, что текущий пользователь — владелец курса, к которому относится задание, или ADMIN.
     * Цепочка: Assignment -> Lesson -> Module -> Course.
     */
    private void ensureAssignmentOwnerOrAdmin(UUID assignmentId) {
        User current = userService.getCurrentUserById();
        if (current.getUserRole() == UserRole.ADMIN) {
            return;
        }
        Assignment assignment = assignmentService.getById(assignmentId);
        Course course = assignment.getLesson().getModule().getCourse();
        if (!course.getTeacher().getUserId().equals(current.getUserId())) {
            throw new InvalidOperationException(
                    "Пользователь id=" + current.getUserId()
                            + " не является владельцем курса id=" + course.getId());
        }
    }

    private void ensureSubmissionBelongsToAssignment(Submission submission, UUID assignmentId) {
        if (!submission.getAssignment().getId().equals(assignmentId)) {
            throw new InvalidOperationException(
                    "Решение id=" + submission.getId() + " не принадлежит заданию id=" + assignmentId);
        }
    }
}