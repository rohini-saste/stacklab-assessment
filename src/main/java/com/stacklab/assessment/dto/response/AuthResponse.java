package com.stacklab.assessment.dto.response;

public record AuthResponse(String token, String tokenType, UserResponse user) {
    public AuthResponse(String token, UserResponse user) {
        this(token, "Bearer", user);
    }
}
