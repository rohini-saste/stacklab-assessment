package com.stacklab.assessment.dto.request;

import com.stacklab.assessment.model.enums.ProjectStatus;
import java.util.UUID;

public record UpdateProjectRequest(
        String name,
        String description,
        ProjectStatus status,
        UUID managerUuid
) {}
