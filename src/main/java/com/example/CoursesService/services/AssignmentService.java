package com.example.CoursesService.services;

import com.example.CoursesService.entities.Assignment;
import com.example.CoursesService.entities.Lesson;
import com.example.CoursesService.exceptions.AssignmentNotFoundException;
import com.example.CoursesService.repositoreis.AssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssignmentService {
    private final AssignmentRepository assignmentRepository;
    private final LessonService lessonService;

    /**
     * Создание задания к уроку.
     */
    @Transactional
    public Assignment createAssignment(UUID lessonId,
                                       String title,
                                       String description,
                                       LocalDateTime dueDate,
                                       Integer maxScore) {
        Lesson lesson = lessonService.getById(lessonId);

        Assignment assignment = new Assignment(lesson, title);
        assignment.setDescription(description);
        assignment.setDueDate(dueDate);
        assignment.setMaxScore(maxScore);

        return assignmentRepository.save(assignment);
    }

    @Transactional(readOnly = true)
    public Assignment getById(UUID assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException(assignmentId));
    }

    @Transactional(readOnly = true)
    public List<Assignment> getByLesson(UUID lessonId) {
        Lesson lesson = lessonService.getById(lessonId);
        return assignmentRepository.findByLesson(lesson);
    }

    @Transactional
    public Assignment updateAssignment(UUID assignmentId,
                                       String newTitle,
                                       String newDescription,
                                       LocalDateTime newDueDate,
                                       Integer newMaxScore) {
        Assignment assignment = getById(assignmentId);

        if (newTitle != null && !newTitle.isBlank()) {
            assignment.setTitle(newTitle);
        }
        if (newDescription != null) {
            assignment.setDescription(newDescription);
        }
        if (newDueDate != null) {
            assignment.setDueDate(newDueDate);
        }
        if (newMaxScore != null) {
            assignment.setMaxScore(newMaxScore);
        }

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public void deleteAssignment(UUID assignmentId) {
        Assignment assignment = getById(assignmentId);
        // Assignment.submissions — cascade = ALL, orphanRemoval = true.
        // Технически удаление снесёт и решения. Но по логике «не терять данные» —
        // запрещаем, если уже есть submissions. (Согласовано с подходом в LessonService.)
        if (!assignment.getSubmissions().isEmpty()) {
            throw new com.example.CoursesService.exceptions.InvalidOperationException(
                    "Нельзя удалить задание id=" + assignmentId
                            + ": по нему уже есть решения студентов ("
                            + assignment.getSubmissions().size() + ").");
        }
        assignmentRepository.delete(assignment);
    }
}