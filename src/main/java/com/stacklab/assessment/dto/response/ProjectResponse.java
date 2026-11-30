package com.stacklab.assessment.dto.response;

import com.stacklab.assessment.model.enums.ProjectStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ProjectResponse(
        UUID uuid,
        String name,
        String description,
        ProjectStatus status,
        UserResponse manager,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
