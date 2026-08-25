package com.makers.loans.domain.model;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public record User(
        UUID id,
        String email,
        String fullName,
        String passwordHash,
        Role role,
        Instant createdAt
) {
    public User {
        email = normalizeEmail(email);
        fullName = requireText(fullName, "El nombre es obligatorio");
        passwordHash = requireText(passwordHash, "El hash de contraseña es obligatorio");
        role = Objects.requireNonNull(role, "El rol es obligatorio");
        createdAt = Objects.requireNonNull(createdAt, "La fecha de creación es obligatoria");
    }

    public User updateProfile(String newEmail, String newFullName) {
        return new User(id, newEmail, newFullName, passwordHash, role, createdAt);
    }

    private static String normalizeEmail(String value) {
        return requireText(value, "El email es obligatorio").toLowerCase(Locale.ROOT);
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}

