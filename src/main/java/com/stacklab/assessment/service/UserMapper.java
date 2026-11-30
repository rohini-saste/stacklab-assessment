package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.response.*;
import com.stacklab.assessment.model.entity.*;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        if (user == null) return null;
        return new UserResponse(
                user.getUuid(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
