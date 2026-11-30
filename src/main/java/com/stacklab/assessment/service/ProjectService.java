package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.request.CreateProjectRequest;
import com.stacklab.assessment.dto.request.UpdateProjectRequest;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.dto.response.ProjectResponse;
import com.stacklab.assessment.exception.ResourceNotFoundException;
import com.stacklab.assessment.model.entity.Project;
import com.stacklab.assessment.model.entity.User;
import com.stacklab.assessment.model.enums.ProjectStatus;
import com.stacklab.assessment.model.enums.Role;
import com.stacklab.assessment.repository.ProjectRepository;
import com.stacklab.assessment.repository.UserRepository;
import com.stacklab.assessment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;
    private final AuditService auditService;
    private final SecurityUtils securityUtils;

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        User manager = null;
        if (request.managerUuid() != null) {
            manager = userRepository.findByUuid(request.managerUuid())
                    .filter(u -> u.getRole() == Role.MANAGER || u.getRole() == Role.ADMIN)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Manager not found or user is not a manager: " + request.managerUuid()));
        }
        Project project = Project.builder()
                .name(request.name())
                .description(request.description())
                .status(ProjectStatus.ACTIVE)
                .manager(manager)
                .build();
        project = projectRepository.save(project);
        User actor = securityUtils.getCurrentUser();
        auditService.logActivity("PROJECT", project.getId(), "CREATED",
                actor, null, project.getName(), "Project created");
        return projectMapper.toResponse(project);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProjectResponse> listProjects(Pageable pageable) {
        return PagedResponse.of(projectRepository.findAll(pageable).map(projectMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(UUID uuid) {
        return projectMapper.toResponse(findByUuid(uuid));
    }

    @Transactional
    public ProjectResponse updateProject(UUID uuid, UpdateProjectRequest request) {
        Project project = findByUuid(uuid);
        String oldName = project.getName();

        if (request.name() != null) project.setName(request.name());
        if (request.description() != null) project.setDescription(request.description());
        if (request.status() != null) project.setStatus(request.status());
        if (request.managerUuid() != null) {
            User manager = userRepository.findByUuid(request.managerUuid())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
            project.setManager(manager);
        }
        project = projectRepository.save(project);
        auditService.logActivity("PROJECT", project.getId(), "UPDATED",
                securityUtils.getCurrentUser(), oldName, project.getName(), "Project updated");
        return projectMapper.toResponse(project);
    }

    @Transactional
    public ProjectResponse archiveProject(UUID uuid) {
        Project project = findByUuid(uuid);
        project.setStatus(ProjectStatus.ARCHIVED);
        project = projectRepository.save(project);
        auditService.logActivity("PROJECT", project.getId(), "ARCHIVED",
                securityUtils.getCurrentUser(), "ACTIVE", "ARCHIVED", "Project archived");
        return projectMapper.toResponse(project);
    }

    private Project findByUuid(UUID uuid) {
        return projectRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + uuid));
    }
}
