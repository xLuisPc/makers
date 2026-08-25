package com.makers.loans.infrastructure.security;

import com.makers.loans.domain.model.Actor;
import com.makers.loans.domain.model.Role;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.UUID;

public final class AuthenticatedActorFactory {
    private AuthenticatedActorFactory() {
    }

    public static Actor from(Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaimAsString("uid"));
        List<String> roles = jwt.getClaimAsStringList("roles");
        Role role = roles != null && roles.contains("ROLE_ADMIN") ? Role.ADMIN : Role.USER;
        return new Actor(userId, role);
    }
}

