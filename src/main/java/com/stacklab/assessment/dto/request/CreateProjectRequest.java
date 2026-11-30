package com.stacklab.assessment.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record CreateProjectRequest(
        @NotBlank String name,
        String description,
        UUID managerUuid
) {}
