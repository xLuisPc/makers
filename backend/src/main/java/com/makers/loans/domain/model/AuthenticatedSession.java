package com.makers.loans.domain.model;

public record AuthenticatedSession(String accessToken, long expiresInSeconds, User user) {
}

