package com.makers.loans.infrastructure.web;

import com.makers.loans.domain.port.in.AuthenticationUseCase;
import com.makers.loans.infrastructure.web.dto.AuthenticationResponse;
import com.makers.loans.infrastructure.web.dto.LoginRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {
    private final AuthenticationUseCase authentication;

    public AuthenticationController(AuthenticationUseCase authentication) {
        this.authentication = authentication;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(AuthenticationResponse.from(
                authentication.login(request.email(), request.password())));
    }
}

