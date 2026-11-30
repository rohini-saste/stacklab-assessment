package com.stacklab.assessment.dto.response;

import com.stacklab.assessment.model.enums.Role;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserResponse(
        UUID uuid,
        String email,
        String fullName,
        Role role,
        boolean isActive,
        OffsetDateTime createdAt
) {}
