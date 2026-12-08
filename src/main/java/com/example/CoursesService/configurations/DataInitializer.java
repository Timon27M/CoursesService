package com.example.CoursesService.configurations;

import com.example.CoursesService.entities.*;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.enums.QuestionType;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.properties.InitDataProperties;
import com.example.CoursesService.repositoreis.UserRepository;
import com.example.CoursesService.services.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Configuration
@Profile("dev")
@RequiredArgsConstructor
@EnableConfigurationProperties(InitDataProperties.class)
public class DataInitializer implements CommandLineRunner {

    private final InitDataProperties props;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final UserService userService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final CourseService courseService;
    private final ModuleService moduleService;
    private final LessonService lessonService;
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;
    private final QuizService quizService;
    private final QuizTakingService quizTakingService;
    private final EnrollmentService enrollmentService;
    private final CourseReviewService courseReviewService;

    @Override
    public void run(String... args) {
        if (!props.enabled()) {
            log.info("DataInitializer: disabled (app.init-data.enabled=false)");
            return;
        }
        log.info("DataInitializer: start");

        User teacher = ensureUser(props.teacherEmail(), props.teacherPassword(), "Иван Преподаватель", UserRole.TEACHER);
        User student1 = ensureUser(props.student1Email(), props.studentPassword(), "Анна Студентова", UserRole.STUDENT);
        User student2 = ensureUser(props.student2Email(), props.studentPassword(), "Пётр Студентов", UserRole.STUDENT);

        // Категории и теги
        var category = ensureCategory("Программирование");
        ensureTag("Java");
        ensureTag("Spring");
        ensureTag("Hibernate");
        ensureTag("Beginner");

        // Курс
        Course course = ensureCourse(teacher, category);

        // Модули
        Module module1 = ensureModule(course, "Введение в Spring", "Базовые понятия", 1);
        Module module2 = ensureModule(course, "Hibernate и JPA", "Работа с ORM", 2);

        // Уроки
        Lesson lesson1 = ensureLesson(module1, "Что такое Spring Boot", "Текст урока...", "https://example.com/video1");
        Lesson lesson2 = ensureLesson(module1, "Первый контроллер", "Текст урока...", null);
        Lesson lesson3 = ensureLesson(module2, "Сущности и связи", "Текст урока...", null);

        // Задание
        Assignment assignment = ensureAssignment(lesson1, "Домашнее задание 1", "Написать Hello World", 100);

        // Тест на модуль 1
        Quiz quiz = ensureQuiz(module1, "Тест по модулю 1", 30);
        Question q1 = ensureQuestion(quiz, "Что такое Spring Boot?", QuestionType.SINGLE_CHOICE);
        AnswerOption q1a = ensureOption(q1, "Фреймворк", true);
        AnswerOption q1b = ensureOption(q1, "База данных", false);

        Question q2 = ensureQuestion(quiz, "Какие аннотации есть в Spring?", QuestionType.MULTIPLE_CHOICE);
        AnswerOption q2a = ensureOption(q2, "@Component", true);
        AnswerOption q2b = ensureOption(q2, "@Service", true);
        AnswerOption q2c = ensureOption(q2, "@Entity", false);

        // Запись студента 1 на курс
        Enrollment enrollment = ensureEnrollment(course, student1);

        // Запись студента 2 на курс (нужна, чтобы он мог оставить отзыв)
        ensureEnrollment(course, student2);

        // Сдача задания студентом 1
        Submission submission = ensureSubmission(assignment, student1, "Мой Hello World", null, null);

        // Прохождение теста студентом 1
        ensureQuizSubmission(quiz, student1,
                Map.of(
                        q1.getId(), List.of(q1a.getId()),
                        q2.getId(), List.of(q2a.getId(), q2b.getId())
                ));

        // Отзыв студента 2 (для проверки unique)
        ensureReview(course, student2, 5, "Отличный курс!");

        log.info("DataInitializer: done. Course id={}, teacher={}, student1={}, student2={}",
                course.getId(), teacher.getEmail(), student1.getEmail(), student2.getEmail());
    }

    // ======================== idempotent helpers ========================

    private User ensureUser(String email, String rawPassword, String name, UserRole role) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User u = new User(email, passwordEncoder.encode(rawPassword));
                    u.setName(name);
                    u.setUserRole(role);
                    User saved = userRepository.save(u);
                    log.info("DataInitializer: created user {} ({})", email, role);
                    return saved;
                });
    }

    private com.example.CoursesService.entities.Category ensureCategory(String name) {
        return categoryService.getAll().stream()
                .filter(c -> c.getName().equals(name))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: created category {}", name);
                    return categoryService.createCategory(name);
                });
    }

    private void ensureTag(String name) {
        try {
            tagService.getByName(name);
        } catch (RuntimeException e) {
            tagService.createTag(name);
            log.info("DataInitializer: created tag {}", name);
        }
    }

    private Course ensureCourse(User teacher, com.example.CoursesService.entities.Category category) {
        // Ищем по title+teacher; если нет — создаём
        return courseService.getByTeacher(teacher.getUserId()).stream()
                .filter(c -> c.getTitle().equals("Основы Spring"))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: created course");
                    return courseService.createCourse(
                            "Основы Spring",
                            "Курс для начинающих",
                            category.getId(),
                            teacher.getUserId(),
                            Set.of("Java", "Spring", "Beginner")
                    );
                });
    }

    private Module ensureModule(Course course, String title, String description, int orderIndex) {
        return moduleService.getModulesByCourse(course.getId()).stream()
                .filter(m -> m.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: created module {}", title);
                    return moduleService.addModuleToCourse(course.getId(), title, description, orderIndex);
                });
    }

    private Lesson ensureLesson(Module module, String title, String content, String videoUrl) {
        return lessonService.getLessonsByModule(module.getId()).stream()
                .filter(l -> l.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: created lesson {}", title);
                    return lessonService.addLessonToModule(module.getId(), title, content, videoUrl);
                });
    }

    private Assignment ensureAssignment(Lesson lesson, String title, String description, Integer maxScore) {
        return assignmentService.getByLesson(lesson.getId()).stream()
                .filter(a -> a.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: created assignment {}", title);
                    return assignmentService.createAssignment(
                            lesson.getId(), title, description,
                            LocalDateTime.now().plusDays(7), maxScore);
                });
    }

    private Quiz ensureQuiz(Module module, String title, Integer timeLimit) {
        try {
            return quizService.getByModule(module.getId());
        } catch (RuntimeException e) {
            log.info("DataInitializer: created quiz {}", title);
            return quizService.createQuiz(module.getId(), title, timeLimit);
        }
    }

    private Question ensureQuestion(Quiz quiz, String text, QuestionType type) {
        return quizService.getQuestions(quiz.getId()).stream()
                .filter(q -> q.getText().equals(text))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: created question '{}'", text);
                    return quizService.addQuestion(quiz.getId(), text, type);
                });
    }

    private AnswerOption ensureOption(Question question, String text, boolean correct) {
        return quizService.getOptions(question.getId()).stream()
                .filter(o -> o.getText().equals(text))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: created option '{}'", text);
                    return quizService.addAnswerOption(question.getId(), text, correct);
                });
    }

    private Enrollment ensureEnrollment(Course course, User student) {
        return enrollmentService.getEnrollmentsByCourse(course.getId()).stream()
                .filter(e -> e.getUser().getUserId().equals(student.getUserId()))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: enrolled {} to course", student.getEmail());
                    return enrollmentService.enrollStudent(course.getId(), student.getUserId());
                });
    }

    private Submission ensureSubmission(Assignment assignment, User student,
                                        String content, Integer score, String feedback) {
        return submissionService.getByAssignment(assignment.getId()).stream()
                .filter(s -> s.getStudent().getUserId().equals(student.getUserId()))
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: submitted assignment by {}", student.getEmail());
                    Submission s = submissionService.submitAssignment(
                            student.getUserId(), assignment.getId(), content);
                    if (score != null) {
                        s = submissionService.gradeSubmission(s.getId(), score, feedback);
                    }
                    return s;
                });
    }

    private QuizSubmission ensureQuizSubmission(Quiz quiz, User student, Map<UUID, List<UUID>> answers) {
        return quizTakingService.getResultsByQuizAndStudent(quiz.getId(), student.getUserId()).stream()
                .findFirst()
                .orElseGet(() -> {
                    log.info("DataInitializer: took quiz by {}", student.getEmail());
                    return quizTakingService.takeQuiz(student.getUserId(), quiz.getId(), answers);
                });
    }

    private void ensureReview(Course course, User student, int rating, String comment) {
        try {
            courseReviewService.getByCourseAndStudent(course.getId(), student.getUserId());
        } catch (RuntimeException e) {
            log.info("DataInitializer: review by {}", student.getEmail());
            courseReviewService.leaveReview(student.getUserId(), course.getId(), rating, comment);
        }
    }
}