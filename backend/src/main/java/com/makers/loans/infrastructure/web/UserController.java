package com.makers.loans.infrastructure.web;

import com.makers.loans.domain.model.User;
import com.makers.loans.domain.port.in.UserUseCase;
import com.makers.loans.infrastructure.web.dto.CreateUserRequest;
import com.makers.loans.infrastructure.web.dto.RegisterUserRequest;
import com.makers.loans.infrastructure.web.dto.UpdateUserRequest;
import com.makers.loans.infrastructure.web.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserUseCase users;

    public UserController(UserUseCase users) {
        this.users = users;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        User created = users.register(request.email(), request.fullName(), request.password());
        return ResponseEntity.created(URI.create("/api/users/" + created.id()))
                .body(UserResponse.from(created));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        User created = users.createByAdmin(request.email(), request.fullName(), request.password(), request.role());
        return ResponseEntity.created(URI.create("/api/users/" + created.id()))
                .body(UserResponse.from(created));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> list() {
        return users.list().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse get(@PathVariable UUID id) {
        return UserResponse.from(users.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
        return UserResponse.from(users.update(id, request.email(), request.fullName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        users.delete(id);
        return ResponseEntity.noContent().build();
    }
}

