package com.example.CoursesService.services;

import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.exceptions.DuplicateEntityException;
import com.example.CoursesService.exceptions.ModuleNotFoundException;
import com.example.CoursesService.repositoreis.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModuleService {
    private final ModuleRepository moduleRepository;
    private final CourseService courseService;

    /**
     * Добавление модуля в курс.
     * @param orderIndex порядковый номер; если null — ставим в конец (count + 1).
     */
    @Transactional
    public Module addModuleToCourse(UUID courseId,
                                    String title,
                                    String description,
                                    Integer orderIndex) {
        Course course = courseService.getById(courseId);

        if (moduleRepository.findByCourseAndTitle(course, title).isPresent()) {
            throw new DuplicateEntityException(
                    "В курсе id=" + courseId + " уже есть модуль с названием '" + title + "'");
        }

        int index = (orderIndex != null)
                ? orderIndex
                : (int) moduleRepository.countByCourse(course) + 1;

        Module module = new Module(course, title);
        module.setDescription(description);
        module.setOrderIndex(index);

        return moduleRepository.save(module);
    }

    @Transactional(readOnly = true)
    public Module getById(UUID moduleId) {
        return moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ModuleNotFoundException(moduleId));
    }

    @Transactional(readOnly = true)
    public List<Module> getModulesByCourse(UUID courseId) {
        Course course = courseService.getById(courseId);
        return moduleRepository.findByCourseOrderByOrderIndexAsc(course);
    }

    @Transactional
    public Module updateModule(UUID moduleId,
                               String newTitle,
                               String newDescription,
                               Integer newOrderIndex) {
        Module module = getById(moduleId);

        if (newTitle != null && !newTitle.isBlank() && !module.getTitle().equals(newTitle)) {
            // проверка дубликата в рамках курса
            moduleRepository.findByCourseAndTitle(module.getCourse(), newTitle)
                    .ifPresent(m -> {
                        throw new DuplicateEntityException(
                                "В курсе уже есть модуль с названием '" + newTitle + "'");
                    });
            module.setTitle(newTitle);
        }
        if (newDescription != null) {
            module.setDescription(newDescription);
        }
        if (newOrderIndex != null) {
            module.setOrderIndex(newOrderIndex);
        }

        return moduleRepository.save(module);
    }

    @Transactional
    public void deleteModule(UUID moduleId) {
        Module module = getById(moduleId);
        // cascade = ALL, orphanRemoval = true на Course.modules и Module.lessons
        // => удалятся уроки, их задания, а также Quiz модуля (если есть) — thanks to cascade на Quiz?
        // ВНИМАНИЕ: в Module.quiz связь @OneToOne(mappedBy = "module", fetch = LAZY) БЕЗ каскада.
        // Если у модуля есть Quiz — удаление упадёт на FK. Проверим и запретим.
        if (module.getQuiz() != null) {
            throw new com.example.CoursesService.exceptions.InvalidOperationException(
                    "Нельзя удалить модуль id=" + moduleId + ": к нему привязан тест (Quiz). "
                            + "Сначала удалите тест.");
        }
        moduleRepository.delete(module);
    }
}