package com.makers.loans.domain.port.out;

public interface PasswordHasherPort {
    String hash(String rawPassword);
}

