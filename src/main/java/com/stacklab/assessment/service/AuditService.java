package com.stacklab.assessment.service;

import com.stacklab.assessment.model.entity.*;
import com.stacklab.assessment.model.enums.NotificationType;
import com.stacklab.assessment.repository.ActivityLogRepository;
import com.stacklab.assessment.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final ActivityLogRepository activityLogRepository;
    private final NotificationRepository notificationRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public void logActivity(String entityType, Long entityId, String action,
                            User performedBy, String oldValue, String newValue, String description) {
        ActivityLog log = ActivityLog.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .performedBy(performedBy)
                .oldValue(oldValue)
                .newValue(newValue)
                .description(description)
                .build();
        activityLogRepository.save(log);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void createNotification(User recipient, Task task, NotificationType type, String message) {
        Notification notification = Notification.builder()
                .user(recipient)
                .task(task)
                .type(type)
                .message(message)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }
}
