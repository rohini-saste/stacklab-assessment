package com.stacklab.assessment.scheduler;

import com.stacklab.assessment.model.entity.Task;
import com.stacklab.assessment.model.enums.NotificationType;
import com.stacklab.assessment.repository.NotificationRepository;
import com.stacklab.assessment.repository.TaskRepository;
import com.stacklab.assessment.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Scheduled jobs for workflow automation:
 * 1. Marks overdue tasks (deadline passed, not completed) every hour.
 * 2. Sends overdue notifications to assignees once per day.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OverdueTaskScheduler {

    private final TaskRepository taskRepository;
    private final AuditService auditService;

    /**
     * Every hour: bulk-update is_overdue flag for all tasks past deadline.
     * Uses a single JPQL UPDATE → one SQL statement, minimal DB roundtrips.
     */
    @Scheduled(cron = "0 0 * * * *")   // top of every hour
    @Transactional
    public void markOverdueTasks() {
        int count = taskRepository.markOverdueTasks(LocalDate.now());
        if (count > 0) {
            log.info("[Scheduler] Marked {} task(s) as overdue", count);
        }
    }

    /**
     * Once per day at 08:00: notify assignees of tasks that became overdue.
     * Only tasks not yet notified (is_overdue was just flipped by above job).
     */
    @Scheduled(cron = "0 0 8 * * *")   // daily at 08:00
    @Transactional
    public void notifyOverdueAssignees() {
        List<Task> overdueTasks = taskRepository.findNewlyOverdueTasks(LocalDate.now());
        for (Task task : overdueTasks) {
            if (task.getAssignee() != null) {
                auditService.createNotification(
                        task.getAssignee(),
                        task,
                        NotificationType.TASK_OVERDUE,
                        String.format("Task '%s' in project '%s' is overdue! Deadline was %s.",
                                task.getTitle(),
                                task.getProject().getName(),
                                task.getDeadline()));
                auditService.logActivity("TASK", task.getId(), "OVERDUE_DETECTED",
                        null, null, task.getDeadline().toString(),
                        "Task is past its deadline and not completed");
            }
        }
        if (!overdueTasks.isEmpty()) {
            log.info("[Scheduler] Sent overdue notifications for {} task(s)", overdueTasks.size());
        }
    }
}
