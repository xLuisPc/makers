package com.makers.loans.domain.port.in;

import com.makers.loans.domain.model.Role;
import com.makers.loans.domain.model.User;

import java.util.List;
import java.util.UUID;

public interface UserUseCase {
    User register(String email, String fullName, String rawPassword);
    User createByAdmin(String email, String fullName, String rawPassword, Role role);
    User get(UUID id);
    List<User> list();
    User update(UUID id, String email, String fullName);
    void delete(UUID id);
}

