package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Assignment;
import com.example.CoursesService.entities.Submission;
import com.example.CoursesService.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, UUID> {
    List<Submission> findByAssignment(Assignment assignment);

    List<Submission> findByStudent(User student);

    Optional<Submission> findByAssignmentAndStudent(Assignment assignment, User student);

    boolean existsByAssignmentAndStudent(Assignment assignment, User student);

    long countByAssignment(Assignment assignment);
}