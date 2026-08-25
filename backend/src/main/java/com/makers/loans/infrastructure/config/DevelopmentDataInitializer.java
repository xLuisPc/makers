package com.makers.loans.infrastructure.config;

import com.makers.loans.domain.model.Role;
import com.makers.loans.domain.model.User;
import com.makers.loans.domain.port.out.PasswordHasherPort;
import com.makers.loans.domain.port.out.UserRepositoryPort;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.Clock;
import java.time.Instant;

@Configuration
@Profile("dev")
public class DevelopmentDataInitializer {
    @Bean
    CommandLineRunner seedDemoUsers(UserRepositoryPort users, PasswordHasherPort passwordHasher, Clock clock) {
        return args -> {
            createIfMissing(users, passwordHasher, clock, "usuario@test.com", "Usuario Demo", Role.USER);
            createIfMissing(users, passwordHasher, clock, "admin@test.com", "Admin Makers", Role.ADMIN);
        };
    }

    private void createIfMissing(UserRepositoryPort users, PasswordHasherPort hasher, Clock clock,
                                 String email, String fullName, Role role) {
        if (!users.existsByEmail(email)) {
            users.save(new User(null, email, fullName, hasher.hash("123"), role, Instant.now(clock)));
        }
    }
}

