package com.stacklab.assessment.unit;

import com.stacklab.assessment.exception.AccessDeniedException;
import com.stacklab.assessment.exception.ConflictException;
import com.stacklab.assessment.exception.ResourceNotFoundException;
import com.stacklab.assessment.model.entity.Project;
import com.stacklab.assessment.model.entity.Task;
import com.stacklab.assessment.model.entity.User;
import com.stacklab.assessment.model.enums.Priority;
import com.stacklab.assessment.model.enums.Role;
import com.stacklab.assessment.model.enums.TaskStatus;
import com.stacklab.assessment.dto.request.CreateTaskRequest;
import com.stacklab.assessment.dto.request.UpdateTaskRequest;
import com.stacklab.assessment.repository.ProjectRepository;
import com.stacklab.assessment.repository.TaskRepository;
import com.stacklab.assessment.repository.UserRepository;
import com.stacklab.assessment.security.SecurityUtils;
import com.stacklab.assessment.service.AuditService;
import com.stacklab.assessment.service.TaskMapper;
import com.stacklab.assessment.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock TaskRepository taskRepository;
    @Mock ProjectRepository projectRepository;
    @Mock UserRepository userRepository;
    @Mock TaskMapper taskMapper;
    @Mock AuditService auditService;
    @Mock SecurityUtils securityUtils;

    @InjectMocks TaskService taskService;

    private User manager;
    private User employee;
    private Project project;
    private Task task;

    @BeforeEach
    void setUp() {
        manager = User.builder().id(1L).uuid(UUID.randomUUID())
                .email("mgr@test.com").role(Role.MANAGER).isActive(true).build();
        employee = User.builder().id(2L).uuid(UUID.randomUUID())
                .email("emp@test.com").role(Role.EMPLOYEE).isActive(true).build();
        project = Project.builder().id(1L).uuid(UUID.randomUUID()).name("Test Project").build();
        task = Task.builder().id(1L).uuid(UUID.randomUUID())
                .title("Test Task").status(TaskStatus.TO_DO)
                .priority(Priority.MEDIUM).project(project).version(0L).build();
    }

    @Test
    void updateTask_versionMismatch_throwsConflict() {
        UUID taskUuid = task.getUuid();
        when(taskRepository.findByUuid(taskUuid)).thenReturn(Optional.of(task));
        when(securityUtils.getCurrentUser()).thenReturn(manager);

        // task.version = 0, request sends version = 5
        UpdateTaskRequest req = new UpdateTaskRequest(null, null, null, null, null, null, 5L);

        assertThatThrownBy(() -> taskService.updateTask(taskUuid, req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("version mismatch");
    }

    @Test
    void updateTask_completionSetsTimestamp() {
        UUID taskUuid = task.getUuid();
        when(taskRepository.findByUuid(taskUuid)).thenReturn(Optional.of(task));
        when(securityUtils.getCurrentUser()).thenReturn(manager);
        when(taskRepository.saveAndFlush(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskMapper.toResponse(any())).thenReturn(null);

        UpdateTaskRequest req = new UpdateTaskRequest(null, null, TaskStatus.COMPLETED,
                null, null, null, 0L);
        taskService.updateTask(taskUuid, req);

        verify(taskRepository).saveAndFlush(argThat(t ->
                t.getStatus() == TaskStatus.COMPLETED && t.getCompletedAt() != null));
        verify(auditService, atLeastOnce()).logActivity(
                eq("TASK"), anyLong(), eq("COMPLETED"), any(), any(), any(), any());
    }

    @Test
    void updateTask_employeeCannotEditOtherTask_throwsAccessDenied() {
        // Task is NOT assigned to employee
        UUID taskUuid = task.getUuid();
        when(taskRepository.findByUuid(taskUuid)).thenReturn(Optional.of(task));
        when(securityUtils.getCurrentUser()).thenReturn(employee);

        UpdateTaskRequest req = new UpdateTaskRequest("New title", null, null, null, null, null, 0L);

        assertThatThrownBy(() -> taskService.updateTask(taskUuid, req))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void createTask_notFound_projectMissing() {
        UUID projectUuid = UUID.randomUUID();
        when(projectRepository.findByUuid(projectUuid)).thenReturn(Optional.empty());

        CreateTaskRequest req = new CreateTaskRequest("Title", null, null, projectUuid, null, null);

        assertThatThrownBy(() -> taskService.createTask(req))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
