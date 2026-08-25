package com.makers.loans.domain.model;

import java.util.Objects;
import java.util.UUID;

public record Actor(UUID userId, Role role) {
    public Actor {
        Objects.requireNonNull(userId, "El usuario autenticado es obligatorio");
        Objects.requireNonNull(role, "El rol autenticado es obligatorio");
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}

