package com.makers.loans.domain.port.out;

import com.makers.loans.domain.model.User;

public interface CredentialVerifierPort {
    User verify(String email, String rawPassword);
}

