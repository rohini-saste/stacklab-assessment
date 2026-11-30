package com.stacklab.assessment.controller;

import com.stacklab.assessment.dto.request.CreateTaskRequest;
import com.stacklab.assessment.dto.request.UpdateTaskRequest;
import com.stacklab.assessment.dto.response.ApiResponse;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.dto.response.TaskResponse;
import com.stacklab.assessment.model.enums.Priority;
import com.stacklab.assessment.model.enums.TaskStatus;
import com.stacklab.assessment.service.TaskService;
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
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Create task (Manager/Admin)")
    public ApiResponse<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
        return ApiResponse.ok("Task created", taskService.createTask(request));
    }

    @GetMapping
    @Operation(summary = "List tasks with optional filters")
    public ApiResponse<PagedResponse<TaskResponse>> listTasks(
            @RequestParam(required = false) UUID project,
            @RequestParam(required = false) UUID assignee,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "DESC") String direction) {
        Sort.Direction dir = Sort.Direction.fromString(direction);
        return ApiResponse.ok(taskService.listTasks(project, assignee, status, priority,
                PageRequest.of(page, size, Sort.by(dir, sort))));
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Get task by UUID")
    public ApiResponse<TaskResponse> getTask(@PathVariable UUID uuid) {
        return ApiResponse.ok(taskService.getTask(uuid));
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update task (version field required for optimistic locking)")
    public ApiResponse<TaskResponse> updateTask(
            @PathVariable UUID uuid,
            @RequestBody UpdateTaskRequest request) {
        return ApiResponse.ok("Task updated", taskService.updateTask(uuid, request));
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Delete task (Manager/Admin)")
    public void deleteTask(@PathVariable UUID uuid) {
        taskService.deleteTask(uuid);
    }
}
