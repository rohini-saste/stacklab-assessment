package com.stacklab.assessment.controller;

import com.stacklab.assessment.dto.request.CreateProjectRequest;
import com.stacklab.assessment.dto.request.UpdateProjectRequest;
import com.stacklab.assessment.dto.response.ApiResponse;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.dto.response.ProjectResponse;
import com.stacklab.assessment.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Project management")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Create project (Manager/Admin)")
    public ApiResponse<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request) {
        return ApiResponse.ok("Project created", projectService.createProject(request));
    }

    @GetMapping
    @Operation(summary = "List all projects")
    public ApiResponse<PagedResponse<ProjectResponse>> listProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort) {
        return ApiResponse.ok(projectService.listProjects(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, sort))));
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Get project by UUID")
    public ApiResponse<ProjectResponse> getProject(@PathVariable UUID uuid) {
        return ApiResponse.ok(projectService.getProject(uuid));
    }

    @PutMapping("/{uuid}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Update project (Manager/Admin)")
    public ApiResponse<ProjectResponse> updateProject(
            @PathVariable UUID uuid,
            @RequestBody UpdateProjectRequest request) {
        return ApiResponse.ok("Project updated", projectService.updateProject(uuid, request));
    }

    @PatchMapping("/{uuid}/archive")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Archive project (Manager/Admin)")
    public ApiResponse<ProjectResponse> archiveProject(@PathVariable UUID uuid) {
        return ApiResponse.ok("Project archived", projectService.archiveProject(uuid));
    }
}
