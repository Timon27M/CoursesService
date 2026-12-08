package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.dto.quiz.requests.CreateAnswerOptionRequest;
import com.example.CoursesService.dto.quiz.requests.CreateQuestionRequest;
import com.example.CoursesService.dto.quiz.requests.CreateQuizRequest;
import com.example.CoursesService.dto.quiz.responses.QuizForStudentResponse;
import com.example.CoursesService.dto.quiz.responses.QuizResponse;
import com.example.CoursesService.dto.quiz.responses.QuizStructureResponse;
import com.example.CoursesService.entities.AnswerOption;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.Question;
import com.example.CoursesService.entities.Quiz;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.CourseService;
import com.example.CoursesService.services.ModuleService;
import com.example.CoursesService.services.QuizService;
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
public class QuizController {
    private final QuizService quizService;
    private final ModuleService moduleService;
    private final CourseService courseService;
    private final UserService userService;

    /**
     * Создание теста для модуля. Один модуль — один тест.
     * Только владелец-преподаватель курса или ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<QuizResponse> createQuiz(@PathVariable UUID courseId,
                                                   @PathVariable UUID moduleId,
                                                   @Valid @RequestBody CreateQuizRequest request) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);

        Quiz quiz = quizService.createQuiz(moduleId, request.title(), request.timeLimit());
        return ResponseEntity.status(HttpStatus.CREATED).body(QuizResponse.from(quiz));
    }

    /**
     * Тест модуля (краткая карточка).
     */
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<QuizResponse> getQuiz(@PathVariable UUID courseId,
                                                @PathVariable UUID moduleId) {
        ensureModuleBelongsToCourse(moduleId, courseId);
        Quiz quiz = quizService.getByModule(moduleId);
        return ResponseEntity.ok(QuizResponse.from(quiz));
    }

    /**
     * Полная структура теста ДЛЯ ПРЕПОДАВАТЕЛЯ (с правильными ответами).
     * Доступно владельцу-преподавателю курса или ADMIN.
     */
    @GetMapping("/structure")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<QuizStructureResponse> getStructure(@PathVariable UUID courseId,
                                                              @PathVariable UUID moduleId) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);

        Quiz quiz = quizService.getByModule(moduleId);
        List<Question> questions = quizService.getQuestions(quiz.getId());
        return ResponseEntity.ok(QuizStructureResponse.from(quiz, questions));
    }

    /**
     * Структура теста ДЛЯ СТУДЕНТА (без правильных ответов).
     */
    @GetMapping("/take")
    @Transactional(readOnly = true)
    public ResponseEntity<QuizForStudentResponse> getForStudent(@PathVariable UUID courseId,
                                                                @PathVariable UUID moduleId) {
        ensureModuleBelongsToCourse(moduleId, courseId);
        Quiz quiz = quizService.getByModule(moduleId);
        List<Question> questions = quizService.getQuestions(quiz.getId());
        return ResponseEntity.ok(QuizForStudentResponse.from(quiz, questions));
    }

    /**
     * Добавление вопроса в тест. Только владелец-преподаватель курса или ADMIN.
     */
    @PostMapping("/questions")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<QuestionResponse> addQuestion(@PathVariable UUID courseId,
                                                        @PathVariable UUID moduleId,
                                                        @Valid @RequestBody CreateQuestionRequest request) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);

        Quiz quiz = quizService.getByModule(moduleId);
        Question question = quizService.addQuestion(quiz.getId(), request.text(), request.type());
        return ResponseEntity.status(HttpStatus.CREATED).body(QuestionResponse.from(question));
    }

    /**
     * Добавление варианта ответа к вопросу. Только владелец-преподаватель курса или ADMIN.
     */
    @PostMapping("/questions/{questionId}/options")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<AnswerOptionResponse> addOption(@PathVariable UUID courseId,
                                                          @PathVariable UUID moduleId,
                                                          @PathVariable UUID questionId,
                                                          @Valid @RequestBody CreateAnswerOptionRequest request) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);
        ensureQuestionBelongsToQuizOfModule(questionId, moduleId);

        AnswerOption option = quizService.addAnswerOption(questionId, request.text(), request.isCorrect());
        return ResponseEntity.status(HttpStatus.CREATED).body(AnswerOptionResponse.from(option));
    }

    /**
     * Валидация структуры теста (для проверки перед публикацией).
     * Только владелец-преподаватель курса или ADMIN.
     */
    @PostMapping("/validate")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> validate(@PathVariable UUID courseId,
                                                           @PathVariable UUID moduleId) {
        ensureCourseOwnerOrAdmin(courseId);
        ensureModuleBelongsToCourse(moduleId, courseId);

        Quiz quiz = quizService.getByModule(moduleId);
        quizService.validateQuizStructure(quiz.getId());
        return ResponseEntity.ok(new DefaultSuccessResponse("Структура теста корректна"));
    }

    // ======================== вложенные DTO-ответы ========================

    public record QuestionResponse(UUID id, UUID quizId, String text,
                                   com.example.CoursesService.enums.QuestionType type) {
        public static QuestionResponse from(Question q) {
            return new QuestionResponse(q.getId(), q.getQuiz().getId(), q.getText(), q.getType());
        }
    }

    public record AnswerOptionResponse(UUID id, UUID questionId, String text, boolean isCorrect) {
        public static AnswerOptionResponse from(AnswerOption o) {
            return new AnswerOptionResponse(o.getId(), o.getQuestion().getId(), o.getText(), o.isCorrect());
        }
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

    private void ensureQuestionBelongsToQuizOfModule(UUID questionId, UUID moduleId) {
        Quiz quiz = quizService.getByModule(moduleId);
        List<Question> questions = quizService.getQuestions(quiz.getId());
        boolean belongs = questions.stream().anyMatch(q -> q.getId().equals(questionId));
        if (!belongs) {
            throw new InvalidOperationException(
                    "Вопрос id=" + questionId + " не принадлежит тесту модуля id=" + moduleId);
        }
    }
}