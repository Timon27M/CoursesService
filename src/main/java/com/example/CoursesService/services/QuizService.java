package com.example.CoursesService.services;

import com.example.CoursesService.entities.AnswerOption;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.Question;
import com.example.CoursesService.entities.Quiz;
import com.example.CoursesService.enums.QuestionType;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.exceptions.QuestionNotFoundException;
import com.example.CoursesService.exceptions.QuizAlreadyExistsForModuleException;
import com.example.CoursesService.exceptions.QuizNotFoundException;
import com.example.CoursesService.repositoreis.AnswerOptionRepository;
import com.example.CoursesService.repositoreis.QuestionRepository;
import com.example.CoursesService.repositoreis.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuizService {
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final ModuleService moduleService;

    /**
     * Создание теста для модуля. Один модуль — один тест.
     */
    @Transactional
    public Quiz createQuiz(UUID moduleId, String title, Integer timeLimit) {
        Module module = moduleService.getById(moduleId);

        if (quizRepository.existsByModule(module)) {
            throw new QuizAlreadyExistsForModuleException(moduleId);
        }

        Quiz quiz = new Quiz(module, title);
        quiz.setTimeLimit(timeLimit);
        return quizRepository.save(quiz);
    }

    /**
     * Добавление вопроса к тесту.
     * Для SINGLE_CHOICE в дальнейшем должен быть ровно один правильный вариант;
     * для MULTIPLE_CHOICE — один или несколько. Проверка — в addAnswerOption/validate.
     */
    @Transactional
    public Question addQuestion(UUID quizId, String text, QuestionType type) {
        Quiz quiz = getById(quizId);
        Question question = new Question(quiz, text);
        question.setType(type);
        return questionRepository.save(question);
    }

    /**
     * Добавление варианта ответа к вопросу.
     */
    @Transactional
    public AnswerOption addAnswerOption(UUID questionId, String text, boolean isCorrect) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));

        AnswerOption option = new AnswerOption(question, text);
        option.setCorrect(isCorrect);
        return answerOptionRepository.save(option);
    }

    /**
     * Проверка корректности структуры теста перед публикацией/прохождением:
     *  - у каждого вопроса есть хотя бы один вариант;
     *  - для SINGLE_CHOICE — ровно один правильный;
     *  - для MULTIPLE_CHOICE — хотя бы один правильный.
     */
    @Transactional(readOnly = true)
    public void validateQuizStructure(UUID quizId) {
        Quiz quiz = getById(quizId);
        List<Question> questions = questionRepository.findByQuiz(quiz);

        if (questions.isEmpty()) {
            throw new InvalidOperationException("Тест id=" + quizId + " не содержит вопросов.");
        }

        for (Question q : questions) {
            List<AnswerOption> options = answerOptionRepository.findByQuestion(q);
            if (options.isEmpty()) {
                throw new InvalidOperationException(
                        "У вопроса id=" + q.getId() + " нет вариантов ответа.");
            }
            long correctCount = options.stream().filter(AnswerOption::isCorrect).count();
            if (q.getType() == QuestionType.SINGLE_CHOICE && correctCount != 1) {
                throw new InvalidOperationException(
                        "У вопроса SINGLE_CHOICE id=" + q.getId()
                                + " должен быть ровно один правильный вариант, сейчас: " + correctCount);
            }
            if (q.getType() == QuestionType.MULTIPLE_CHOICE && correctCount < 1) {
                throw new InvalidOperationException(
                        "У вопроса MULTIPLE_CHOICE id=" + q.getId()
                                + " должен быть хотя бы один правильный вариант.");
            }
        }
    }

    @Transactional(readOnly = true)
    public Quiz getById(UUID quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new QuizNotFoundException(quizId));
    }

    @Transactional(readOnly = true)
    public Quiz getByModule(UUID moduleId) {
        Module module = moduleService.getById(moduleId);
        return quizRepository.findByModule(module)
                .orElseThrow(() -> new QuizNotFoundException(
                        "Для модуля id=" + moduleId + " тест не создан."));
    }

    @Transactional(readOnly = true)
    public List<Question> getQuestions(UUID quizId) {
        Quiz quiz = getById(quizId);
        return questionRepository.findByQuiz(quiz);
    }

    @Transactional(readOnly = true)
    public List<AnswerOption> getOptions(UUID questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));
        return answerOptionRepository.findByQuestion(question);
    }
}