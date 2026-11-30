package com.stacklab.assessment.dto.response;

import com.stacklab.assessment.model.enums.NotificationType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID uuid,
        NotificationType type,
        String message,
        boolean isRead,
        UUID taskUuid,
        OffsetDateTime createdAt
) {}
