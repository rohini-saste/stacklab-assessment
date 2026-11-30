package com.stacklab.assessment.dto.request;

import com.stacklab.assessment.model.enums.Role;
import jakarta.validation.constraints.Email;

public record UpdateUserRequest(
        @Email String email,
        String fullName,
        Role role,
        Boolean isActive
) {}
