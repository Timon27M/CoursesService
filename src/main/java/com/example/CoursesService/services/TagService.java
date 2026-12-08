package com.example.CoursesService.services;

import com.example.CoursesService.entities.Tag;
import com.example.CoursesService.exceptions.DuplicateEntityException;
import com.example.CoursesService.exceptions.TagNotFoundException;
import com.example.CoursesService.repositoreis.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tagRepository;

    @Transactional
    public Tag createTag(String name) {
        if (tagRepository.existsByName(name)) {
            throw new DuplicateEntityException("Тег с названием '" + name + "' уже существует");
        }
        return tagRepository.save(new Tag(name));
    }

    /**
     * Возвращает существующий тег или создаёт новый.
     * Удобно при создании/обновлении курса, когда теги передаются по имени.
     */
    @Transactional
    public Tag getOrCreate(String name) {
        return tagRepository.findByName(name)
                .orElseGet(() -> tagRepository.save(new Tag(name)));
    }

    @Transactional(readOnly = true)
    public Tag getById(UUID id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Tag getByName(String name) {
        return tagRepository.findByName(name)
                .orElseThrow(() -> new TagNotFoundException(name));
    }

    @Transactional(readOnly = true)
    public List<Tag> getAll() {
        return tagRepository.findAll();
    }

    @Transactional
    public Tag updateName(UUID id, String newName) {
        Tag tag = getById(id);
        if (!tag.getName().equals(newName) && tagRepository.existsByName(newName)) {
            throw new DuplicateEntityException("Тег с названием '" + newName + "' уже существует");
        }
        tag.setName(newName);
        return tagRepository.save(tag);
    }

    @Transactional
    public void deleteTag(UUID id) {
        Tag tag = getById(id);
        // Связь M-M: при удалении тега из course_tag Hibernate сам почистит join-таблицу,
        // но сами курсы останутся. Это безопасно.
        tagRepository.delete(tag);
    }
}