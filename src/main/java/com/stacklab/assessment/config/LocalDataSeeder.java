package com.stacklab.assessment.config;

import com.stacklab.assessment.model.entity.*;
import com.stacklab.assessment.model.enums.*;
import com.stacklab.assessment.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Slf4j
@Component
@Profile("local")
@RequiredArgsConstructor
public class LocalDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final NotificationRepository notificationRepository;
    private final ActivityLogRepository activityLogRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        User admin = userRepository.findByEmail("admin@stacklab.com").orElseGet(() ->
                userRepository.save(User.builder()
                        .email("admin@stacklab.com")
                        .password(passwordEncoder.encode("Admin@123"))
                        .fullName("System Administrator")
                        .role(Role.ADMIN)
                        .isActive(true)
                        .build()));

        if (projectRepository.count() > 0) {
            return;
        }

        User manager = userRepository.save(User.builder()
                .email("manager@stacklab.com")
                .password(passwordEncoder.encode("Manager@123"))
                .fullName("Priya Sharma")
                .role(Role.MANAGER)
                .isActive(true)
                .build());

        User rohini = userRepository.save(User.builder()
                .email("rohini@stacklab.com")
                .password(passwordEncoder.encode("Employee@123"))
                .fullName("Rohini Saste")
                .role(Role.EMPLOYEE)
                .isActive(true)
                .build());

        User gaurav = userRepository.save(User.builder()
                .email("gaurav@stacklab.com")
                .password(passwordEncoder.encode("Employee@123"))
                .fullName("Gaurav Saste")
                .role(Role.EMPLOYEE)
                .isActive(true)
                .build());

        Project portal = projectRepository.save(Project.builder()
                .name("Customer Portal Redesign")
                .description("Modernize customer dashboard and self-service flows")
                .status(ProjectStatus.ACTIVE)
                .manager(manager)
                .build());

        Project mobileApi = projectRepository.save(Project.builder()
                .name("Mobile API v2")
                .description("REST endpoints and push notifications for iOS/Android")
                .status(ProjectStatus.ACTIVE)
                .manager(manager)
                .build());

        projectRepository.save(Project.builder()
                .name("Legacy Migration")
                .description("Completed Q3 database migration")
                .status(ProjectStatus.ARCHIVED)
                .manager(manager)
                .build());

        Task t1 = taskRepository.save(Task.builder()
                .title("Design login & onboarding UI")
                .description("Create clean responsive screens")
                .status(TaskStatus.COMPLETED)
                .priority(Priority.HIGH)
                .project(portal)
                .assignee(rohini)
                .deadline(LocalDate.now().minusDays(2))
                .completedAt(OffsetDateTime.now().minusDays(3))
                .isOverdue(false)
                .build());

        Task t2 = taskRepository.save(Task.builder()
                .title("Implement JWT token refresh")
                .description("Add secure token validation and expiry handling")
                .status(TaskStatus.IN_PROGRESS)
                .priority(Priority.CRITICAL)
                .project(mobileApi)
                .assignee(rohini)
                .deadline(LocalDate.now().plusDays(4))
                .build());

        Task t3 = taskRepository.save(Task.builder()
                .title("Fix payment webhook timeout")
                .description("Investigate retry behavior on slow responses")
                .status(TaskStatus.TO_DO)
                .priority(Priority.CRITICAL)
                .project(portal)
                .assignee(gaurav)
                .deadline(LocalDate.now().minusDays(3))
                .isOverdue(true)
                .build());

        Task t4 = taskRepository.save(Task.builder()
                .title("Write API integration tests")
                .description("Cover auth, tasks, and conflict handling")
                .status(TaskStatus.REVIEW)
                .priority(Priority.MEDIUM)
                .project(mobileApi)
                .assignee(gaurav)
                .deadline(LocalDate.now().plusDays(2))
                .build());

        Task t5 = taskRepository.save(Task.builder()
                .title("Set up analytics dashboard")
                .description("Aggregate task metrics by status and priority")
                .status(TaskStatus.COMPLETED)
                .priority(Priority.MEDIUM)
                .project(portal)
                .assignee(gaurav)
                .deadline(LocalDate.now().minusDays(1))
                .completedAt(OffsetDateTime.now().minusDays(1))
                .isOverdue(false)
                .build());

        taskRepository.save(Task.builder()
                .title("Update onboarding documentation")
                .description("Document setup steps for new team members")
                .status(TaskStatus.TO_DO)
                .priority(Priority.LOW)
                .project(portal)
                .assignee(rohini)
                .deadline(LocalDate.now().plusDays(10))
                .build());

        notificationRepository.save(Notification.builder()
                .user(rohini)
                .task(t2)
                .type(NotificationType.TASK_ASSIGNED)
                .message("You have been assigned to 'Implement JWT token refresh' in Mobile API v2.")
                .isRead(false)
                .build());

        notificationRepository.save(Notification.builder()
                .user(gaurav)
                .task(t3)
                .type(NotificationType.TASK_OVERDUE)
                .message("Task 'Fix payment webhook timeout' is overdue.")
                .isRead(false)
                .build());

        activityLogRepository.save(ActivityLog.builder()
                .entityType("TASK")
                .entityId(t1.getId())
                .action("COMPLETED")
                .performedBy(rohini)
                .oldValue("IN_PROGRESS")
                .newValue("COMPLETED")
                .description("Task completed by Rohini Saste")
                .build());

        activityLogRepository.save(ActivityLog.builder()
                .entityType("PROJECT")
                .entityId(portal.getId())
                .action("CREATED")
                .performedBy(admin)
                .newValue(portal.getName())
                .description("Seeded sample project")
                .build());

        log.info("[LocalDataSeeder] Seeded sample users, projects, tasks, notifications, and activity logs.");
    }
}
