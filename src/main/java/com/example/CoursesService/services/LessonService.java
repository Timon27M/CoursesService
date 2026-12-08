package com.example.CoursesService.services;

import com.example.CoursesService.entities.Lesson;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.exceptions.DuplicateEntityException;
import com.example.CoursesService.exceptions.LessonNotFoundException;
import com.example.CoursesService.repositoreis.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LessonService {
    private final LessonRepository lessonRepository;
    private final ModuleService moduleService;

    @Transactional
    public Lesson addLessonToModule(UUID moduleId,
                                    String title,
                                    String content,
                                    String videoUrl) {
        Module module = moduleService.getById(moduleId);

        if (lessonRepository.findByModuleAndTitle(module, title).isPresent()) {
            throw new DuplicateEntityException(
                    "В модуле id=" + moduleId + " уже есть урок с названием '" + title + "'");
        }

        Lesson lesson = new Lesson(module, title);
        lesson.setContent(content);
        lesson.setVideoUrl(videoUrl);

        return lessonRepository.save(lesson);
    }

    @Transactional(readOnly = true)
    public Lesson getById(UUID lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new LessonNotFoundException(lessonId));
    }

    @Transactional(readOnly = true)
    public List<Lesson> getLessonsByModule(UUID moduleId) {
        Module module = moduleService.getById(moduleId);
        return lessonRepository.findByModule(module);
    }

    @Transactional
    public Lesson updateLesson(UUID lessonId,
                               String newTitle,
                               String newContent,
                               String newVideoUrl) {
        Lesson lesson = getById(lessonId);

        if (newTitle != null && !newTitle.isBlank() && !lesson.getTitle().equals(newTitle)) {
            lessonRepository.findByModuleAndTitle(lesson.getModule(), newTitle)
                    .ifPresent(l -> {
                        throw new DuplicateEntityException(
                                "В модуле уже есть урок с названием '" + newTitle + "'");
                    });
            lesson.setTitle(newTitle);
        }
        if (newContent != null) {
            lesson.setContent(newContent);
        }
        if (newVideoUrl != null) {
            lesson.setVideoUrl(newVideoUrl);
        }

        return lessonRepository.save(lesson);
    }

    @Transactional
    public void deleteLesson(UUID lessonId) {
        Lesson lesson = getById(lessonId);
        // cascade = ALL, orphanRemoval = true на Lesson.assignments
        // => задания удалятся вместе с уроком.
        // Но если по заданиям уже есть Submission — FK-ошибка, т.к. в Assignment.submissions
        // cascade = ALL, orphanRemoval = true, а Submission ссылается на Assignment (nullable=false).
        // Проверим наличие решений и запретим удаление, чтобы не терять данные студентов.
        boolean hasSubmissions = lesson.getAssignments().stream()
                .anyMatch(a -> !a.getSubmissions().isEmpty());
        if (hasSubmissions) {
            throw new com.example.CoursesService.exceptions.InvalidOperationException(
                    "Нельзя удалить урок id=" + lessonId + ": по его заданиям уже есть решения студентов. "
                            + "Удалите решения или архивируйте урок.");
        }
        lessonRepository.delete(lesson);
    }
}