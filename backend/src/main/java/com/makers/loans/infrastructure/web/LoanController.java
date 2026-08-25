package com.makers.loans.infrastructure.web;

import com.makers.loans.domain.model.Actor;
import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.port.in.LoanUseCase;
import com.makers.loans.infrastructure.security.AuthenticatedActorFactory;
import com.makers.loans.infrastructure.web.dto.LoanDecisionRequest;
import com.makers.loans.infrastructure.web.dto.LoanRequest;
import com.makers.loans.infrastructure.web.dto.LoanResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanUseCase loans;

    public LoanController(LoanUseCase loans) {
        this.loans = loans;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> request(@AuthenticationPrincipal Jwt jwt,
                                                @Valid @RequestBody LoanRequest request) {
        Loan created = loans.request(actor(jwt), request.amount(), request.termMonths());
        return ResponseEntity.created(URI.create("/api/loans/" + created.id()))
                .body(LoanResponse.from(created));
    }

    @GetMapping
    public List<LoanResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return loans.list(actor(jwt)).stream().map(LoanResponse::from).toList();
    }

    @GetMapping("/{id}")
    public LoanResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return LoanResponse.from(loans.get(actor(jwt), id));
    }

    @PutMapping("/{id}")
    public LoanResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                               @Valid @RequestBody LoanRequest request) {
        return LoanResponse.from(loans.update(actor(jwt), id, request.amount(), request.termMonths()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public LoanResponse decide(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                               @Valid @RequestBody LoanDecisionRequest request) {
        return LoanResponse.from(loans.decide(actor(jwt), id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        loans.delete(actor(jwt), id);
        return ResponseEntity.noContent().build();
    }

    private Actor actor(Jwt jwt) {
        return AuthenticatedActorFactory.from(jwt);
    }
}

