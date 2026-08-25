package com.makers.loans.infrastructure.web.dto;

import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.model.LoanStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LoanResponse(
        UUID id,
        UUID userId,
        BigDecimal amount,
        int termMonths,
        LoanStatus status,
        Instant createdAt,
        Instant decidedAt,
        Long version
) {
    public static LoanResponse from(Loan loan) {
        return new LoanResponse(loan.id(), loan.userId(), loan.amount(), loan.termMonths(), loan.status(),
                loan.createdAt(), loan.decidedAt(), loan.version());
    }
}

