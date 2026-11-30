package com.stacklab.assessment.dto.response;

import com.stacklab.assessment.model.enums.Priority;
import com.stacklab.assessment.model.enums.TaskStatus;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TaskResponse(
        UUID uuid,
        String title,
        String description,
        TaskStatus status,
        Priority priority,
        UUID projectUuid,
        String projectName,
        UserResponse assignee,
        LocalDate deadline,
        OffsetDateTime completedAt,
        boolean isOverdue,
        Long version,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
