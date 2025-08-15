package com.fitness.userservice.dto;

import com.fitness.userservice.model.UserRole;

import java.time.LocalDateTime;

public record UserResponse(
        String id,
        String email,
        String firstName,
        String lastName,
        UserRole role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

