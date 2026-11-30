package com.stacklab.assessment.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ActivityLogResponse(
        UUID uuid,
        String entityType,
        Long entityId,
        String action,
        String performedBy,
        String oldValue,
        String newValue,
        String description,
        OffsetDateTime createdAt
) {}
