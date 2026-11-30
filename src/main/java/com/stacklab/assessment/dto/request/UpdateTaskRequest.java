package com.stacklab.assessment.dto.request;

import com.stacklab.assessment.model.enums.Priority;
import com.stacklab.assessment.model.enums.TaskStatus;

import java.time.LocalDate;
import java.util.UUID;

/**
 * version field is REQUIRED for optimistic-locking concurrency control.
 * The client must echo back the version it last read.
 */
public record UpdateTaskRequest(
        String title,
        String description,
        TaskStatus status,
        Priority priority,
        UUID assigneeUuid,
        LocalDate deadline,
        Long version
) {}
