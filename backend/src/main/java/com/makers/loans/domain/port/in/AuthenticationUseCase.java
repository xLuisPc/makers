package com.makers.loans.domain.port.in;

import com.makers.loans.domain.model.AuthenticatedSession;

public interface AuthenticationUseCase {
    AuthenticatedSession login(String email, String password);
}

