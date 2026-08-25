package com.makers.loans.infrastructure.security;

import com.makers.loans.domain.model.User;
import com.makers.loans.domain.port.out.CredentialVerifierPort;
import com.makers.loans.domain.port.out.UserRepositoryPort;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class SpringCredentialVerifier implements CredentialVerifierPort {
    private final AuthenticationManager authenticationManager;
    private final UserRepositoryPort users;

    public SpringCredentialVerifier(AuthenticationManager authenticationManager, UserRepositoryPort users) {
        this.authenticationManager = authenticationManager;
        this.users = users;
    }

    @Override
    public User verify(String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(normalizedEmail, rawPassword));
        return users.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
    }
}

