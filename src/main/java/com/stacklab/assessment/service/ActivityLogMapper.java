package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.response.*;
import com.stacklab.assessment.model.entity.*;
import org.springframework.stereotype.Component;

@Component
public class ActivityLogMapper {
    public ActivityLogResponse toResponse(ActivityLog log) {
        return new ActivityLogResponse(
                log.getUuid(),
                log.getEntityType(),
                log.getEntityId(),
                log.getAction(),
                log.getPerformedBy() != null ? log.getPerformedBy().getFullName() : "System",
                log.getOldValue(),
                log.getNewValue(),
                log.getDescription(),
                log.getCreatedAt()
        );
    }
}
