package com.example.CoursesService;

import com.example.CoursesService.entities.AnswerOption;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.Question;
import com.example.CoursesService.entities.Quiz;
import com.example.CoursesService.entities.QuizSubmission;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.QuestionType;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.exceptions.InvalidQuizAnswerException;
import com.example.CoursesService.exceptions.QuizAlreadyExistsForModuleException;
import com.example.CoursesService.services.ModuleService;
import com.example.CoursesService.services.QuizService;
import com.example.CoursesService.services.QuizTakingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuizIntegrationTest extends AbstractIntegrationTest {

    @Autowired private TestDataFactory factory;
    @Autowired private ModuleService moduleService;
    @Autowired private QuizService quizService;
    @Autowired private QuizTakingService quizTakingService;

    private User student;
    private Quiz quiz;
    private Question q1;
    private AnswerOption q1Correct;
    private AnswerOption q1Wrong;
    private Question q2;
    private AnswerOption q2a;
    private AnswerOption q2b;
    private AnswerOption q2c;

    @BeforeEach
    void setUp() {
        User teacher = factory.createTeacher();
        student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        Module module = moduleService.addModuleToCourse(course.getId(), "M", null, 1);

        quiz = quizService.createQuiz(module.getId(), "Quiz", 30);
        q1 = quizService.addQuestion(quiz.getId(), "Q1", QuestionType.SINGLE_CHOICE);
        q1Correct = quizService.addAnswerOption(q1.getId(), "A", true);
        q1Wrong = quizService.addAnswerOption(q1.getId(), "B", false);

        q2 = quizService.addQuestion(quiz.getId(), "Q2", QuestionType.MULTIPLE_CHOICE);
        q2a = quizService.addAnswerOption(q2.getId(), "A", true);
        q2b = quizService.addAnswerOption(q2.getId(), "B", true);
        q2c = quizService.addAnswerOption(q2.getId(), "C", false);
    }

    @Test
    void createQuiz_duplicateForModule_throws() {
        Module module = quiz.getModule();
        assertThatThrownBy(() -> quizService.createQuiz(module.getId(), "Another", 10))
                .isInstanceOf(QuizAlreadyExistsForModuleException.class);
    }

    @Test
    void validateQuizStructure_correct() {
        quizService.validateQuizStructure(quiz.getId()); // не бросает
    }

    @Test
    void validateQuizStructure_singleChoiceWithTwoCorrect_throws() {
        quizService.addAnswerOption(q1.getId(), "C", true); // теперь 2 правильных у SINGLE_CHOICE

        assertThatThrownBy(() -> quizService.validateQuizStructure(quiz.getId()))
                .isInstanceOf(InvalidOperationException.class);
    }

    @Test
    void takeQuiz_allCorrect_scoreEqualsQuestionCount() {
        QuizSubmission result = quizTakingService.takeQuiz(student.getUserId(), quiz.getId(),
                Map.of(
                        q1.getId(), List.of(q1Correct.getId()),
                        q2.getId(), List.of(q2a.getId(), q2b.getId())
                ));

        assertThat(result.getScore()).isEqualTo(2);
    }

    @Test
    void takeQuiz_partialCorrect_scoresOnlyFullMatches() {
        // q1 правильно, q2 — выбран только один из двух правильных => q2 не засчитан
        QuizSubmission result = quizTakingService.takeQuiz(student.getUserId(), quiz.getId(),
                Map.of(
                        q1.getId(), List.of(q1Correct.getId()),
                        q2.getId(), List.of(q2a.getId())
                ));

        assertThat(result.getScore()).isEqualTo(1);
    }

    @Test
    void takeQuiz_singleChoiceWithTwoSelected_throws() {
        assertThatThrownBy(() -> quizTakingService.takeQuiz(student.getUserId(), quiz.getId(),
                Map.of(
                        q1.getId(), List.of(q1Correct.getId(), q1Wrong.getId()),
                        q2.getId(), List.of(q2a.getId(), q2b.getId())
                )))
                .isInstanceOf(InvalidQuizAnswerException.class);
    }

    @Test
    void takeQuiz_missingQuestion_throws() {
        assertThatThrownBy(() -> quizTakingService.takeQuiz(student.getUserId(), quiz.getId(),
                Map.of(q1.getId(), List.of(q1Correct.getId()))))
                .isInstanceOf(InvalidQuizAnswerException.class);
    }

    @Test
    void takeQuiz_foreignOption_throws() {
        assertThatThrownBy(() -> quizTakingService.takeQuiz(student.getUserId(), quiz.getId(),
                Map.of(
                        q1.getId(), List.of(q2a.getId()), // вариант от другого вопроса
                        q2.getId(), List.of(q2a.getId(), q2b.getId())
                )))
                .isInstanceOf(InvalidQuizAnswerException.class);
    }
}