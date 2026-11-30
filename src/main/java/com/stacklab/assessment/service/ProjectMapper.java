package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.response.*;
import com.stacklab.assessment.model.entity.*;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {
    private final UserMapper userMapper;

    public ProjectMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public ProjectResponse toResponse(Project p) {
        return new ProjectResponse(
                p.getUuid(),
                p.getName(),
                p.getDescription(),
                p.getStatus(),
                userMapper.toResponse(p.getManager()),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
