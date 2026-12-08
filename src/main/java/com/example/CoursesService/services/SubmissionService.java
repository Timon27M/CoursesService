package com.example.CoursesService.services;

import com.example.CoursesService.entities.Assignment;
import com.example.CoursesService.entities.Submission;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.AlreadySubmittedException;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.exceptions.SubmissionNotFoundException;
import com.example.CoursesService.repositoreis.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubmissionService {
    private final SubmissionRepository submissionRepository;
    private final AssignmentService assignmentService;
    private final UserService userService;

    /**
     * Отправка решения студентом.
     * Проверки:
     *  - пользователь существует и имеет роль STUDENT;
     *  - задание существует;
     *  - студент ещё не сдавал это задание (unique constraint на БД + проверка в сервисе).
     */
    @Transactional
    public Submission submitAssignment(UUID studentId, UUID assignmentId, String content) {
        User student = userService.getUserById(studentId);
        if (student.getUserRole() != UserRole.STUDENT) {
            throw new InvalidOperationException(
                    "Пользователь id=" + studentId + " не является студентом (роль: "
                            + student.getUserRole() + "). Сдавать задания могут только студенты.");
        }

        Assignment assignment = assignmentService.getById(assignmentId);

        if (submissionRepository.existsByAssignmentAndStudent(assignment, student)) {
            throw new AlreadySubmittedException(assignmentId, studentId);
        }

        Submission submission = new Submission(assignment, student);
        submission.setContent(content);
        // score и feedback остаются null до проверки преподавателем

        return submissionRepository.save(submission);
    }

    /**
     * Оценивание решения преподавателем.
     * @param score балл (может быть null — «снять оценку»)
     * @param feedback комментарий (может быть null)
     */
    @Transactional
    public Submission gradeSubmission(UUID submissionId, Integer score, String feedback) {
        Submission submission = getById(submissionId);

        if (score != null) {
            Integer max = submission.getAssignment().getMaxScore();
            if (max != null && score > max) {
                throw new InvalidOperationException(
                        "Балл (" + score + ") превышает максимальный для задания (" + max + ")");
            }
            if (score < 0) {
                throw new InvalidOperationException("Балл не может быть отрицательным");
            }
        }

        submission.setScore(score);
        submission.setFeedback(feedback);
        return submissionRepository.save(submission);
    }

    @Transactional(readOnly = true)
    public Submission getById(UUID submissionId) {
        return submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
    }

    @Transactional(readOnly = true)
    public List<Submission> getByAssignment(UUID assignmentId) {
        Assignment assignment = assignmentService.getById(assignmentId);
        return submissionRepository.findByAssignment(assignment);
    }

    @Transactional(readOnly = true)
    public List<Submission> getByStudent(UUID studentId) {
        User student = userService.getUserById(studentId);
        return submissionRepository.findByStudent(student);
    }

    @Transactional(readOnly = true)
    public Submission getByAssignmentAndStudent(UUID assignmentId, UUID studentId) {
        Assignment assignment = assignmentService.getById(assignmentId);
        User student = userService.getUserById(studentId);
        return submissionRepository.findByAssignmentAndStudent(assignment, student)
                .orElseThrow(() -> new SubmissionNotFoundException(
                        "Студент id=" + studentId + " не сдавал задание id=" + assignmentId));
    }

    @Transactional
    public void deleteSubmission(UUID submissionId) {
        Submission submission = getById(submissionId);
        submissionRepository.delete(submission);
    }
}