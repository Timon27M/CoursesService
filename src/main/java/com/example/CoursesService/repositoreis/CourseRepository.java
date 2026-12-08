package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Category;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Tag;
import com.example.CoursesService.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByCategory(Category category);

    List<Course> findByTeacher(User teacher);

    List<Course> findByTagsContaining(Tag tag);

    boolean existsByTitleAndTeacher(String title, User teacher);

//    // Подтягиваем модули и уроки одним запросом (обход lazy для чтения структуры)
//    @Query("select distinct c from Course c " +
//            "left join fetch c.modules m " +
//            "left join fetch m.lessons " +
//            "where c.id = :id")
//    Optional<Course> findByIdWithStructure(@Param("id") UUID id);

    // 1) курс + модули
    @Query("select distinct c from Course c " +
            "left join fetch c.modules " +
            "where c.id = :id")
    Optional<Course> findByIdWithModules(@Param("id") UUID id);

    // 2) модуль + уроки (по списку id модулей)
    @Query("select distinct m from Module m " +
            "left join fetch m.lessons " +
            "where m.id in :moduleIds")
    List<Module> findModulesWithLessons(@Param("moduleIds") List<UUID> moduleIds);
}