package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.request.CreateTaskRequest;
import com.stacklab.assessment.dto.request.UpdateTaskRequest;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.dto.response.TaskResponse;
import com.stacklab.assessment.exception.AccessDeniedException;
import com.stacklab.assessment.exception.ConflictException;
import com.stacklab.assessment.exception.ResourceNotFoundException;
import com.stacklab.assessment.model.entity.Project;
import com.stacklab.assessment.model.entity.Task;
import com.stacklab.assessment.model.entity.User;
import com.stacklab.assessment.model.enums.NotificationType;
import com.stacklab.assessment.model.enums.Priority;
import com.stacklab.assessment.model.enums.Role;
import com.stacklab.assessment.model.enums.TaskStatus;
import com.stacklab.assessment.repository.NotificationRepository;
import com.stacklab.assessment.repository.ProjectRepository;
import com.stacklab.assessment.repository.TaskRepository;
import com.stacklab.assessment.repository.UserRepository;
import com.stacklab.assessment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final TaskMapper taskMapper;
    private final AuditService auditService;
    private final SecurityUtils securityUtils;

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        Project project = projectRepository.findByUuid(request.projectUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        User assignee = null;
        if (request.assigneeUuid() != null) {
            assignee = userRepository.findByUuid(request.assigneeUuid())
                    .filter(User::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found or inactive"));
        }

        Task task = Task.builder()
                .title(request.title())
                .description(request.description())
                .priority(request.priority() != null ? request.priority() : Priority.MEDIUM)
                .status(TaskStatus.TO_DO)
                .project(project)
                .assignee(assignee)
                .deadline(request.deadline())
                .build();
        task = taskRepository.saveAndFlush(task);

        User actor = securityUtils.getCurrentUser();
        auditService.logActivity("TASK", task.getId(), "CREATED", actor,
                null, task.getTitle(), "Task created in project " + project.getName());

        // Send notification if assigned
        if (assignee != null) {
            sendAssignmentNotification(task, assignee);
        }

        return taskMapper.toResponse(task);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TaskResponse> listTasks(UUID projectUuid, UUID assigneeUuid,
                                                  TaskStatus status, Priority priority,
                                                  Pageable pageable) {
        Page<Task> page;

        if (projectUuid != null) {
            Project project = projectRepository.findByUuid(projectUuid)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
            page = taskRepository.findAllByProjectId(project.getId(), pageable);
        } else if (assigneeUuid != null) {
            User assignee = userRepository.findByUuid(assigneeUuid)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            page = taskRepository.findAllByAssigneeId(assignee.getId(), pageable);
        } else if (status != null) {
            page = taskRepository.findAllByStatus(status, pageable);
        } else if (priority != null) {
            page = taskRepository.findAllByPriority(priority, pageable);
        } else {
            page = taskRepository.findAll(pageable);
        }

        // Employees can only see their own tasks
        User current = securityUtils.getCurrentUser();
        if (current.getRole() == Role.EMPLOYEE) {
            page = taskRepository.findAllByAssigneeId(current.getId(), pageable);
        }

        return PagedResponse.of(page.map(taskMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(UUID uuid) {
        Task task = findByUuid(uuid);
        checkReadAccess(task);
        return taskMapper.toResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(UUID uuid, UpdateTaskRequest request) {
        Task task = findByUuid(uuid);
        checkWriteAccess(task);

        // Optimistic locking version check
        if (request.version() != null && !request.version().equals(task.getVersion())) {
            throw new ConflictException(
                    "Task version mismatch. Expected version " + task.getVersion()
                    + " but received " + request.version()
                    + ". Please reload and retry.");
        }

        String oldStatus = task.getStatus().name();
        String oldAssigneeId = task.getAssignee() != null
                ? task.getAssignee().getUuid().toString() : null;

        if (request.title() != null) task.setTitle(request.title());
        if (request.description() != null) task.setDescription(request.description());
        if (request.priority() != null) task.setPriority(request.priority());
        if (request.deadline() != null) task.setDeadline(request.deadline());

        // Status transition
        if (request.status() != null && request.status() != task.getStatus()) {
            task.setStatus(request.status());
            if (request.status() == TaskStatus.COMPLETED) {
                task.setCompletedAt(OffsetDateTime.now());
                task.setOverdue(false);
            }
        }

        // Assignee change
        User newAssignee = task.getAssignee();
        if (request.assigneeUuid() != null) {
            newAssignee = userRepository.findByUuid(request.assigneeUuid())
                    .filter(User::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            boolean assigneeChanged = task.getAssignee() == null
                    || !task.getAssignee().getUuid().equals(request.assigneeUuid());
            task.setAssignee(newAssignee);
            if (assigneeChanged) {
                sendAssignmentNotification(task, newAssignee);
            }
        }

        task = taskRepository.saveAndFlush(task);

        User actor = securityUtils.getCurrentUser();
        auditService.logActivity("TASK", task.getId(), "UPDATED", actor,
                "status=" + oldStatus, "status=" + task.getStatus().name(),
                "Task updated by " + actor.getFullName());

        if (task.getStatus() == TaskStatus.COMPLETED) {
            auditService.logActivity("TASK", task.getId(), "COMPLETED", actor,
                    null, task.getCompletedAt().toString(), "Task marked as completed");
        }

        return taskMapper.toResponse(task);
    }

    @Transactional
    public void deleteTask(UUID uuid) {
        Task task = findByUuid(uuid);
        User actor = securityUtils.getCurrentUser();
        auditService.logActivity("TASK", task.getId(), "DELETED", actor,
                task.getTitle(), null, "Task deleted");
        notificationRepository.detachTask(task.getId());
        taskRepository.delete(task);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Task findByUuid(UUID uuid) {
        return taskRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + uuid));
    }

    private void checkReadAccess(Task task) {
        User current = securityUtils.getCurrentUser();
        if (current.getRole() == Role.EMPLOYEE) {
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(current.getId())) {
                throw new AccessDeniedException("You can only view tasks assigned to you.");
            }
        }
    }

    private void checkWriteAccess(Task task) {
        User current = securityUtils.getCurrentUser();
        if (current.getRole() == Role.EMPLOYEE) {
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(current.getId())) {
                throw new AccessDeniedException("You can only update tasks assigned to you.");
            }
        }
    }

    private void sendAssignmentNotification(Task task, User assignee) {
        auditService.createNotification(
                assignee, task, NotificationType.TASK_ASSIGNED,
                String.format("You have been assigned to task '%s' in project '%s'.",
                        task.getTitle(), task.getProject().getName()));
        auditService.logActivity("TASK", task.getId(), "ASSIGNED",
                securityUtils.getCurrentUser(), null,
                assignee.getFullName(), "Task assigned to " + assignee.getFullName());
    }
}
