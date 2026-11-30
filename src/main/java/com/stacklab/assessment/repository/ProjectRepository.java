package com.stacklab.assessment.repository;

import com.stacklab.assessment.model.entity.Project;
import com.stacklab.assessment.model.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByUuid(UUID uuid);

    Page<Project> findAllByStatus(ProjectStatus status, Pageable pageable);

    Page<Project> findAllByManagerId(Long managerId, Pageable pageable);

    @Query("SELECT COUNT(p) FROM Project p WHERE p.status = 'ACTIVE'")
    long countActiveProjects();

    long countByStatus(ProjectStatus status);
}
