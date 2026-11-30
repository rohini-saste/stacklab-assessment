package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.response.*;
import com.stacklab.assessment.model.entity.*;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {
    private final UserMapper userMapper;

    public TaskMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public TaskResponse toResponse(Task t) {
        return new TaskResponse(
                t.getUuid(),
                t.getTitle(),
                t.getDescription(),
                t.getStatus(),
                t.getPriority(),
                t.getProject().getUuid(),
                t.getProject().getName(),
                userMapper.toResponse(t.getAssignee()),
                t.getDeadline(),
                t.getCompletedAt(),
                t.isOverdue(),
                t.getVersion(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
