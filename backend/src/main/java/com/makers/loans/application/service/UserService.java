package com.makers.loans.application.service;

import com.makers.loans.application.exception.ConflictException;
import com.makers.loans.application.exception.ResourceNotFoundException;
import com.makers.loans.domain.model.Role;
import com.makers.loans.domain.model.User;
import com.makers.loans.domain.port.in.UserUseCase;
import com.makers.loans.domain.port.out.LoanRepositoryPort;
import com.makers.loans.domain.port.out.PasswordHasherPort;
import com.makers.loans.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserService implements UserUseCase {
    private final UserRepositoryPort users;
    private final LoanRepositoryPort loans;
    private final PasswordHasherPort passwordHasher;
    private final Clock clock;

    public UserService(UserRepositoryPort users, LoanRepositoryPort loans,
                       PasswordHasherPort passwordHasher, Clock clock) {
        this.users = users;
        this.loans = loans;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public User register(String email, String fullName, String rawPassword) {
        return create(email, fullName, rawPassword, Role.USER);
    }

    @Override
    @Transactional
    public User createByAdmin(String email, String fullName, String rawPassword, Role role) {
        return create(email, fullName, rawPassword, role);
    }

    @Override
    public User get(UUID id) {
        return users.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public List<User> list() {
        return users.findAll();
    }

    @Override
    @Transactional
    public User update(UUID id, String email, String fullName) {
        User current = get(id);
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        users.findByEmail(normalizedEmail)
                .filter(existing -> !existing.id().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Ya existe un usuario con ese email");
                });
        return users.save(current.updateProfile(normalizedEmail, fullName));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        get(id);
        if (loans.existsByUserId(id)) {
            throw new ConflictException("No se puede eliminar un usuario que tiene préstamos; se conserva la trazabilidad");
        }
        users.deleteById(id);
    }

    private User create(String email, String fullName, String rawPassword, Role role) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Ya existe un usuario con ese email");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        User user = new User(null, normalizedEmail, fullName, passwordHasher.hash(rawPassword), role,
                Instant.now(clock));
        return users.save(user);
    }

    private ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("No existe el usuario " + id);
    }
}

