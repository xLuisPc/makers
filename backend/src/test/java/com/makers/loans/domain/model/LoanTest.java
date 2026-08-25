package com.makers.loans.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanTest {
    private static final Instant NOW = Instant.parse("2026-08-24T12:00:00Z");

    @Test
    void createsPendingLoanWithValidData() {
        Loan loan = Loan.request(UUID.randomUUID(), new BigDecimal("2500.00"), 24, NOW);

        assertThat(loan.status()).isEqualTo(LoanStatus.PENDING);
        assertThat(loan.decidedAt()).isNull();
    }

    @Test
    void rejectsAmountOutsideBusinessRange() {
        UUID userId = UUID.randomUUID();

        assertThatThrownBy(() -> Loan.request(userId, new BigDecimal("99.99"), 12, NOW))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("monto");
    }

    @Test
    void onlyPendingLoanCanBeDecided() {
        Loan approved = Loan.request(UUID.randomUUID(), new BigDecimal("1000.00"), 12, NOW)
                .decide(LoanStatus.APPROVED, NOW.plusSeconds(60));

        assertThatThrownBy(() -> approved.decide(LoanStatus.REJECTED, NOW.plusSeconds(120)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("decisión final");
    }

    @Test
    void pendingIsNotAValidDecision() {
        Loan loan = Loan.request(UUID.randomUUID(), new BigDecimal("1000.00"), 12, NOW);

        assertThatThrownBy(() -> loan.decide(LoanStatus.PENDING, NOW.plusSeconds(60)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("APPROVED");
    }
}

