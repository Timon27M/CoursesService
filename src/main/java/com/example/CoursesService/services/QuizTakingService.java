package com.example.CoursesService.services;

import com.example.CoursesService.entities.AnswerOption;
import com.example.CoursesService.entities.Question;
import com.example.CoursesService.entities.Quiz;
import com.example.CoursesService.entities.QuizSubmission;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.exceptions.InvalidQuizAnswerException;
import com.example.CoursesService.repositoreis.AnswerOptionRepository;
import com.example.CoursesService.repositoreis.QuestionRepository;
import com.example.CoursesService.repositoreis.QuizSubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizTakingService {
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final QuizService quizService;
    private final UserService userService;

    /**
     * Прохождение теста студентом.
     *
     * @param studentId        id студента
     * @param quizId           id теста
     * @param answers          Map: questionId -> список выбранных optionId.
     *                         Для SINGLE_CHOICE — список из одного элемента.
     *                         Для MULTIPLE_CHOICE — набор выбранных.
     * @return сохранённый QuizSubmission с итоговым score (кол-во правильных вопросов)
     */
    @Transactional
    public QuizSubmission takeQuiz(UUID studentId,
                                   UUID quizId,
                                   Map<UUID, List<UUID>> answers) {
        User student = userService.getUserById(studentId);
        if (student.getUserRole() != UserRole.STUDENT) {
            throw new InvalidOperationException(
                    "Пользователь id=" + studentId + " не является студентом (роль: "
                            + student.getUserRole() + "). Проходить тесты могут только студенты.");
        }

        Quiz quiz = quizService.getById(quizId);

        // Проверяем, что структура теста корректна (иначе подсчёт бессмыслен)
        quizService.validateQuizStructure(quizId);

        List<Question> questions = questionRepository.findByQuiz(quiz);
        if (questions.isEmpty()) {
            throw new InvalidOperationException("Тест id=" + quizId + " не содержит вопросов.");
        }

        // Проверяем, что в answers переданы все вопросы теста и нет лишних
        Set<UUID> questionIds = questions.stream().map(Question::getId).collect(Collectors.toSet());
        if (!answers.keySet().equals(questionIds)) {
            throw new InvalidQuizAnswerException(
                    "Ответы должны содержать ровно все вопросы теста. Ожидалось: " + questionIds
                            + ", получено: " + answers.keySet());
        }

        int score = 0;

        for (Question question : questions) {
            List<UUID> selectedIds = answers.get(question.getId());

            // Валидация выбранных вариантов: они должны принадлежать этому вопросу
            Set<UUID> optionsOfQuestion = answerOptionRepository.findByQuestion(question)
                    .stream().map(AnswerOption::getId).collect(Collectors.toSet());

            if (selectedIds == null || selectedIds.isEmpty()) {
                throw new InvalidQuizAnswerException(
                        "Не выбран вариант для вопроса id=" + question.getId());
            }
            if (!optionsOfQuestion.containsAll(selectedIds)) {
                throw new InvalidQuizAnswerException(
                        "Для вопроса id=" + question.getId()
                                + " переданы варианты, не принадлежащие этому вопросу.");
            }

            // Для SINGLE_CHOICE — ровно один выбранный
            if (question.getType() == com.example.CoursesService.enums.QuestionType.SINGLE_CHOICE
                    && selectedIds.size() != 1) {
                throw new InvalidQuizAnswerException(
                        "Для вопроса SINGLE_CHOICE id=" + question.getId()
                                + " должен быть выбран ровно один вариант.");
            }

            // Множество выбранных
            Set<UUID> selectedSet = new HashSet<>(selectedIds);

            // Множество правильных
            Set<UUID> correctSet = answerOptionRepository.findByQuestionAndIsCorrectTrue(question)
                    .stream().map(AnswerOption::getId).collect(Collectors.toSet());

            // Полное совпадение = 1 балл
            if (selectedSet.equals(correctSet)) {
                score++;
            }
        }

        QuizSubmission submission = new QuizSubmission(quiz, student, score);
        return quizSubmissionRepository.save(submission);
    }

    @Transactional(readOnly = true)
    public List<QuizSubmission> getResultsByStudent(UUID studentId) {
        User student = userService.getUserById(studentId);
        return quizSubmissionRepository.findByStudent(student);
    }

    @Transactional(readOnly = true)
    public List<QuizSubmission> getResultsByQuiz(UUID quizId) {
        Quiz quiz = quizService.getById(quizId);
        return quizSubmissionRepository.findByQuiz(quiz);
    }

    @Transactional(readOnly = true)
    public List<QuizSubmission> getResultsByQuizAndStudent(UUID quizId, UUID studentId) {
        Quiz quiz = quizService.getById(quizId);
        User student = userService.getUserById(studentId);
        return quizSubmissionRepository.findByQuizAndStudent(quiz, student);
    }
}