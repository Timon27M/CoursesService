package com.example.CoursesService.services;

import com.example.CoursesService.entities.Category;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.Tag;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.CourseHasEnrollmentsException;
import com.example.CoursesService.exceptions.CourseNotFoundException;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.repositoreis.CourseRepository;
import com.example.CoursesService.repositoreis.CourseReviewRepository;
import com.example.CoursesService.repositoreis.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final UserService userService;

    /**
     * Создание курса.
     * @param title       название
     * @param description описание (может быть null)
     * @param categoryId  id категории (обязательно)
     * @param teacherId   id пользователя-преподавателя
     * @param tagNames    имена тегов (могут быть null/пустыми) — существующие подтянутся, новые создадутся
     */
    @Transactional
    public Course createCourse(String title,
                               String description,
                               UUID categoryId,
                               UUID teacherId,
                               Set<String> tagNames) {
        Category category = categoryService.getById(categoryId);
        User teacher = userService.getUserById(teacherId);

        if (teacher.getUserRole() != UserRole.TEACHER) {
            throw new InvalidOperationException(
                    "Пользователь id=" + teacherId + " не является преподавателем (роль: "
                            + teacher.getUserRole() + ")");
        }

        Course course = new Course(title, category, teacher);
        course.setDescription(description);

        if (tagNames != null && !tagNames.isEmpty()) {
            Set<Tag> tags = new HashSet<>();
            for (String tagName : tagNames) {
                tags.add(tagService.getOrCreate(tagName));
            }
            course.setTags(tags);
        }

        return courseRepository.save(course);
    }

    /**
     * Обновление базовых полей курса. Преподавателя и категорию не меняем
     * (в сущности они updatable = false), поэтому только title/description/tags.
     */
    @Transactional
    public Course updateCourse(UUID courseId,
                               String newTitle,
                               String newDescription,
                               Set<String> tagNames) {
        Course course = getById(courseId);

        if (newTitle != null && !newTitle.isBlank()) {
            course.setTitle(newTitle);
        }
        if (newDescription != null) {
            course.setDescription(newDescription);
        }
        if (tagNames != null) {
            Set<Tag> tags = new HashSet<>();
            for (String tagName : tagNames) {
                tags.add(tagService.getOrCreate(tagName));
            }
            course.getTags().clear();
            course.getTags().addAll(tags);
        }

        return courseRepository.save(course);
    }

    /**
     * Удаление курса.
     * Структура Module -> Lesson -> Assignment удаляется каскадно (cascade = ALL, orphanRemoval = true).
     * Но если есть записи студентов (Enrollment) — запрещаем, чтобы не терять данные.
     */
    @Transactional
    public void deleteCourse(UUID courseId) {
        Course course = courseRepository.getById(courseId);

        long enrollments = enrollmentRepository.countByCourse(course);
        if (enrollments > 0) {
            throw new CourseHasEnrollmentsException(courseId, enrollments);
        }

        courseRepository.delete(course);
    }

    @Transactional(readOnly = true)
    public Course getById(UUID courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));
    }

    /**
     * Полная структура курса (модули + уроки) одним запросом.
     * Обходит LazyInitializationException при чтении вне транзакции.
     */
    @Transactional(readOnly = true)
    public Course getByIdWithStructure(UUID courseId) {
        Course course = courseRepository.findByIdWithModules(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));

        // Явно инициализируем lessons у каждого модуля (внутри транзакции)
        for (Module module : course.getModules()) {
            module.getLessons().size(); // triggers lazy load внутри сессии
        }
        return course;
    }

    @Transactional(readOnly = true)
    public List<Course> getAll() {
        return courseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Course> getByCategory(UUID categoryId) {
        Category category = categoryService.getById(categoryId);
        return courseRepository.findByCategory(category);
    }

    @Transactional(readOnly = true)
    public List<Course> getByTeacher(UUID teacherId) {
        User teacher = userService.getUserById(teacherId);
        return courseRepository.findByTeacher(teacher);
    }

    @Transactional(readOnly = true)
    public List<Course> getByTag(String tagName) {
        Tag tag = tagService.getByName(tagName);
        return courseRepository.findByTagsContaining(tag);
    }

    /**
     * Добавление тега к курсу (если тега ещё нет — создаётся).
     */
    @Transactional
    public Course addTag(UUID courseId, String tagName) {
        Course course = getById(courseId);
        Tag tag = tagService.getOrCreate(tagName);
        course.getTags().add(tag); // M-M, владелец связи Course
        return courseRepository.save(course);
    }

    @Transactional
    public Course removeTag(UUID courseId, String tagName) {

        Course course = getById(courseId);
        Tag tag = tagService.getByName(tagName);
        course.getTags().remove(tag);
        return courseRepository.save(course);
    }
}