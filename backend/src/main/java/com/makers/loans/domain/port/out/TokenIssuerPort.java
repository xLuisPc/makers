package com.makers.loans.domain.port.out;

import com.makers.loans.domain.model.User;

public interface TokenIssuerPort {
    IssuedToken issue(User user);

    record IssuedToken(String value, long expiresInSeconds) {
    }
}

