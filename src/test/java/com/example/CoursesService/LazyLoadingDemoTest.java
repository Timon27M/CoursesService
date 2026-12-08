package com.example.CoursesService;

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
        // Готовим данные в отдельной транзакции
        UUID courseId = transactionTemplate.execute(status -> {
            User teacher = factory.createTeacher();
            Course course = factory.createCourse(teacher);
            Module m = moduleService.addModuleToCourse(course.getId(), "M", null, 1);
            return course.getId();
        });

        // Загружаем курс БЕЗ структуры (modules — lazy) в отдельной транзакции
        Course course = transactionTemplate.execute(status -> courseService.getById(courseId));

        // Транзакция закрыта. Обращаемся к lazy-коллекции -> LazyInitializationException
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

        // Загружаем курс СО структурой через JOIN FETCH (getByIdWithStructure)
        Course course = transactionTemplate.execute(status -> courseService.getByIdWithStructure(courseId));

        // Транзакция закрыта, но коллекция уже инициализирована -> работает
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

        // Обращаемся к коллекции ВНУТРИ транзакции -> работает
        Integer size = transactionTemplate.execute(status -> {
            Course course = courseService.getById(courseId);
            return course.getModules().size(); // инициализация внутри сессии
        });

        assertThat(size).isEqualTo(1);
    }
}