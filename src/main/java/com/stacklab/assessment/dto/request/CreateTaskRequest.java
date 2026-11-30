package com.stacklab.assessment.dto.request;

import com.stacklab.assessment.model.enums.Priority;
import com.stacklab.assessment.model.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateTaskRequest(
        @NotBlank String title,
        String description,
        Priority priority,
        @NotNull UUID projectUuid,
        UUID assigneeUuid,
        LocalDate deadline
) {}
