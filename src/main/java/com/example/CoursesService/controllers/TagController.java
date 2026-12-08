package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.dto.tag.requests.CreateTagRequest;
import com.example.CoursesService.dto.tag.requests.UpdateTagRequest;
import com.example.CoursesService.dto.tag.responses.TagResponse;
import com.example.CoursesService.services.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TagResponse> create(@Valid @RequestBody CreateTagRequest request) {
        TagResponse response = TagResponse.from(tagService.createTag(request.name()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TagResponse>> getAll() {
        List<TagResponse> response = tagService.getAll().stream()
                .map(TagResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(TagResponse.from(tagService.getById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TagResponse> update(@PathVariable UUID id,
                                              @Valid @RequestBody UpdateTagRequest request) {
        TagResponse response = TagResponse.from(tagService.updateName(id, request.name()));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> delete(@PathVariable UUID id) {
        tagService.deleteTag(id);
        return ResponseEntity.ok(new DefaultSuccessResponse("Тег удалён"));
    }
}