package com.makers.loans.infrastructure.web.dto;

import com.makers.loans.domain.model.AuthenticatedSession;

public record AuthenticationResponse(
        String tokenType,
        String accessToken,
        long expiresIn,
        UserResponse user
) {
    public static AuthenticationResponse from(AuthenticatedSession session) {
        return new AuthenticationResponse("Bearer", session.accessToken(), session.expiresInSeconds(),
                UserResponse.from(session.user()));
    }
}

