package com.makers.loans.infrastructure.web.dto;

import com.makers.loans.domain.model.Role;
import com.makers.loans.domain.model.User;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String fullName,
        Role role,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.id(), user.email(), user.fullName(), user.role(), user.createdAt());
    }
}

