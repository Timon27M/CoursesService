package com.example.CoursesService.integration;

import com.example.CoursesService.entities.Category;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.repositoreis.UserRepository;
import com.example.CoursesService.services.CategoryService;
import com.example.CoursesService.services.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TestDataFactory {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;
    private final CourseService courseService;

    public User createTeacher() {
        return createUser("teacher_" + UUID.randomUUID() + "@test.com", UserRole.TEACHER);
    }

    public User createStudent() {
        return createUser("student_" + UUID.randomUUID() + "@test.com", UserRole.STUDENT);
    }

    public User createAdmin() {
        return createUser("admin_" + UUID.randomUUID() + "@test.com", UserRole.ADMIN);
    }

    private User createUser(String email, UserRole role) {
        User u = new User(email, passwordEncoder.encode("password123"));
        u.setName(role.name() + " User");
        u.setUserRole(role);
        return userRepository.save(u);
    }

    public Category createCategory() {
        return categoryService.createCategory("Category_" + UUID.randomUUID());
    }

    public Course createCourse(User teacher) {
        Category category = createCategory();
        return courseService.createCourse(
                "Course_" + UUID.randomUUID(),
                "Description",
                category.getId(),
                teacher.getUserId(),
                Set.of("tag1", "tag2")
        );
    }
}