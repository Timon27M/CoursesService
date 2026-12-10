package com.example.CoursesService.integration;

import com.example.CoursesService.AbstractIntegrationTest;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Lesson;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.exceptions.CourseHasEnrollmentsException;
import com.example.CoursesService.exceptions.CourseNotFoundException;
import com.example.CoursesService.repositoreis.CourseRepository;
import com.example.CoursesService.repositoreis.LessonRepository;
import com.example.CoursesService.repositoreis.ModuleRepository;
import com.example.CoursesService.services.CourseService;
import com.example.CoursesService.services.EnrollmentService;
import com.example.CoursesService.services.LessonService;
import com.example.CoursesService.services.ModuleService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourseCrudIntegrationTest extends AbstractIntegrationTest {

    @Autowired private TestDataFactory factory;
    @Autowired private CourseService courseService;
    @Autowired private ModuleService moduleService;
    @Autowired private LessonService lessonService;
    @Autowired private EnrollmentService enrollmentService;
    @Autowired private ModuleRepository moduleRepository;
    @Autowired private LessonRepository lessonRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private EntityManager entityManager;

    @Test
    void createCourse_withModulesAndLessons_cascadePersists() {
        User teacher = factory.createTeacher();
        Course course = factory.createCourse(teacher);

        Module module = moduleService.addModuleToCourse(course.getId(), "Module 1", "desc", 1);
        lessonService.addLessonToModule(module.getId(), "Lesson 1", "content", null);
        lessonService.addLessonToModule(module.getId(), "Lesson 2", "content", null);

        entityManager.flush();
        entityManager.clear();

        Course loaded = courseService.getByIdWithStructure(course.getId());
        assertThat(loaded.getModules()).hasSize(1);
        assertThat(loaded.getModules().get(0).getLessons()).hasSize(2);
    }

    @Test
    void readCourse_byId() {
        User teacher = factory.createTeacher();
        Course created = factory.createCourse(teacher);

        Course found = courseService.getById(created.getId());
        assertThat(found.getTitle()).isEqualTo(created.getTitle());
        assertThat(found.getTeacher().getUserId()).isEqualTo(teacher.getUserId());
    }

    @Test
    void readCourse_notFound_throws() {
        assertThatThrownBy(() -> courseService.getById(UUID.randomUUID()))
                .isInstanceOf(CourseNotFoundException.class);
    }

    @Test
    void updateCourse_changesTitleAndDescription() {
        User teacher = factory.createTeacher();
        Course course = factory.createCourse(teacher);

        Course updated = courseService.updateCourse(course.getId(), "New title", "New desc", null);

        assertThat(updated.getTitle()).isEqualTo("New title");
        assertThat(updated.getDescription()).isEqualTo("New desc");
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void deleteCourse_cascadesModulesAndLessons() {
        User teacher = factory.createTeacher();
        Course course = factory.createCourse(teacher);
        Module module = moduleService.addModuleToCourse(course.getId(), "M1", null, 1);
        Lesson lesson = lessonService.addLessonToModule(module.getId(), "L1", "c", null);

        UUID courseId = course.getId();
        UUID moduleId = module.getId();
        UUID lessonId = lesson.getId();

        courseService.deleteCourse(courseId);

        // Проверяем, что удалён именно наш курс/модуль/урок
        assertThat(courseRepository.findById(courseId)).isEmpty();
        assertThat(moduleRepository.findById(moduleId)).isEmpty();
        assertThat(lessonRepository.findById(lessonId)).isEmpty();
    }

    @Test
    void deleteCourse_withEnrollments_throws() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        enrollmentService.enrollStudent(course.getId(), student.getUserId());

        assertThatThrownBy(() -> courseService.deleteCourse(course.getId()))
                .isInstanceOf(CourseHasEnrollmentsException.class);

        // Курс остался
        assertThat(courseService.getById(course.getId())).isNotNull();
    }
}