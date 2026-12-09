package com.example.CoursesService.integration;

import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.services.CourseService;
import com.example.CoursesService.services.ModuleService;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class LazyLoadingDemoTest {

    @Autowired private TestDataFactory factory;
    @Autowired private CourseService courseService;
    @Autowired private ModuleService moduleService;
    @Autowired private TransactionTemplate transactionTemplate;

    @Test
    void lazyCollection_throwsOutsideTransaction() {
        UUID courseId = transactionTemplate.execute(status -> {
            User teacher = factory.createTeacher();
            Course course = factory.createCourse(teacher);
            Module m = moduleService.addModuleToCourse(course.getId(), "M", null, 1);
            return course.getId();
        });

        Course course = transactionTemplate.execute(status -> courseService.getById(courseId));

        assertThatThrownBy(() -> course.getModules().size())
                .isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void lazyCollection_worksWithJoinFetch() {
        UUID courseId = transactionTemplate.execute(status -> {
            User teacher = factory.createTeacher();
            Course course = factory.createCourse(teacher);
            moduleService.addModuleToCourse(course.getId(), "M", null, 1);
            return course.getId();
        });

        Course course = transactionTemplate.execute(status -> courseService.getByIdWithStructure(courseId));

        assertThat(course.getModules()).hasSize(1);
    }

    @Test
    void lazyCollection_worksInsideTransaction() {
        UUID courseId = transactionTemplate.execute(status -> {
            User teacher = factory.createTeacher();
            Course course = factory.createCourse(teacher);
            moduleService.addModuleToCourse(course.getId(), "M", null, 1);
            return course.getId();
        });

        Integer size = transactionTemplate.execute(status -> {
            Course course = courseService.getById(courseId);
            return course.getModules().size();
        });

        assertThat(size).isEqualTo(1);
    }
}