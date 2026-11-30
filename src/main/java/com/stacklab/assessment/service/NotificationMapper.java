package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.response.*;
import com.stacklab.assessment.model.entity.*;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {
    public NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(
                n.getUuid(),
                n.getType(),
                n.getMessage(),
                n.isRead(),
                n.getTask() != null ? n.getTask().getUuid() : null,
                n.getCreatedAt()
        );
    }
}
