package com.makers.loans.application.service;

import com.makers.loans.domain.model.AuthenticatedSession;
import com.makers.loans.domain.model.User;
import com.makers.loans.domain.port.in.AuthenticationUseCase;
import com.makers.loans.domain.port.out.CredentialVerifierPort;
import com.makers.loans.domain.port.out.TokenIssuerPort;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService implements AuthenticationUseCase {
    private final CredentialVerifierPort credentialVerifier;
    private final TokenIssuerPort tokenIssuer;

    public AuthenticationService(CredentialVerifierPort credentialVerifier, TokenIssuerPort tokenIssuer) {
        this.credentialVerifier = credentialVerifier;
        this.tokenIssuer = tokenIssuer;
    }

    @Override
    public AuthenticatedSession login(String email, String password) {
        User user = credentialVerifier.verify(email, password);
        TokenIssuerPort.IssuedToken token = tokenIssuer.issue(user);
        return new AuthenticatedSession(token.value(), token.expiresInSeconds(), user);
    }
}

