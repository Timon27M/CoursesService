package com.example.CoursesService.integration;

import com.example.CoursesService.AbstractIntegrationTest;
import com.example.CoursesService.entities.Assignment;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Lesson;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.Submission;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.exceptions.AlreadySubmittedException;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.AssignmentService;
import com.example.CoursesService.services.LessonService;
import com.example.CoursesService.services.ModuleService;
import com.example.CoursesService.services.SubmissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubmissionIntegrationTest extends AbstractIntegrationTest {

    @Autowired private TestDataFactory factory;
    @Autowired private ModuleService moduleService;
    @Autowired private LessonService lessonService;
    @Autowired private AssignmentService assignmentService;
    @Autowired private SubmissionService submissionService;

    private User student;
    private Assignment assignment;

    @BeforeEach
    void setUp() {
        User teacher = factory.createTeacher();
        student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        Module module = moduleService.addModuleToCourse(course.getId(), "M", null, 1);
        Lesson lesson = lessonService.addLessonToModule(module.getId(), "L", "c", null);
        assignment = assignmentService.createAssignment(lesson.getId(), "HW", "do it", null, 100);
    }

    @Test
    void submitAssignment_success() {
        Submission s = submissionService.submitAssignment(student.getUserId(), assignment.getId(), "my work");

        assertThat(s.getId()).isNotNull();
        assertThat(s.getScore()).isNull(); // ещё не оценено
        assertThat(submissionService.getByStudent(student.getUserId())).hasSize(1);
    }

    @Test
    void submitAssignment_duplicate_throws() {
        submissionService.submitAssignment(student.getUserId(), assignment.getId(), "work1");

        assertThatThrownBy(() ->
                submissionService.submitAssignment(student.getUserId(), assignment.getId(), "work2"))
                .isInstanceOf(AlreadySubmittedException.class);
    }

    @Test
    void gradeSubmission_success() {
        Submission s = submissionService.submitAssignment(student.getUserId(), assignment.getId(), "work");

        Submission graded = submissionService.gradeSubmission(s.getId(), 85, "Good job");

        assertThat(graded.getScore()).isEqualTo(85);
        assertThat(graded.getFeedback()).isEqualTo("Good job");
    }

    @Test
    void gradeSubmission_scoreAboveMax_throws() {
        Submission s = submissionService.submitAssignment(student.getUserId(), assignment.getId(), "work");

        assertThatThrownBy(() -> submissionService.gradeSubmission(s.getId(), 150, null))
                .isInstanceOf(InvalidOperationException.class);
    }

    @Test
    void gradeSubmission_negativeScore_throws() {
        Submission s = submissionService.submitAssignment(student.getUserId(), assignment.getId(), "work");

        assertThatThrownBy(() -> submissionService.gradeSubmission(s.getId(), -1, null))
                .isInstanceOf(InvalidOperationException.class);
    }
}