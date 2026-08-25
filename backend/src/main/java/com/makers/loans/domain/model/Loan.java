package com.makers.loans.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Loan(
        UUID id,
        UUID userId,
        BigDecimal amount,
        int termMonths,
        LoanStatus status,
        Instant createdAt,
        Instant decidedAt,
        Long version
) {
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("100.00");
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000.00");
    public static final int MIN_TERM_MONTHS = 1;
    public static final int MAX_TERM_MONTHS = 360;

    public Loan {
        userId = Objects.requireNonNull(userId, "El usuario es obligatorio");
        amount = validateAmount(amount);
        validateTerm(termMonths);
        status = Objects.requireNonNull(status, "El estado es obligatorio");
        createdAt = Objects.requireNonNull(createdAt, "La fecha de creación es obligatoria");

        if (status == LoanStatus.PENDING && decidedAt != null) {
            throw new IllegalArgumentException("Un préstamo pendiente no puede tener fecha de decisión");
        }
        if (status != LoanStatus.PENDING && decidedAt == null) {
            throw new IllegalArgumentException("Un préstamo decidido debe tener fecha de decisión");
        }
    }

    public static Loan request(UUID userId, BigDecimal amount, int termMonths, Instant now) {
        return new Loan(null, userId, amount, termMonths, LoanStatus.PENDING, now, null, null);
    }

    public Loan revise(BigDecimal newAmount, int newTermMonths) {
        requirePending("Solo se puede editar un préstamo pendiente");
        return new Loan(id, userId, newAmount, newTermMonths, status, createdAt, decidedAt, version);
    }

    public Loan decide(LoanStatus decision, Instant now) {
        requirePending("El préstamo ya tiene una decisión final");
        if (decision == LoanStatus.PENDING) {
            throw new IllegalArgumentException("La decisión debe ser APPROVED o REJECTED");
        }
        return new Loan(id, userId, amount, termMonths, decision, createdAt,
                Objects.requireNonNull(now, "La fecha de decisión es obligatoria"), version);
    }

    private void requirePending(String message) {
        if (status != LoanStatus.PENDING) {
            throw new IllegalStateException(message);
        }
    }

    private static BigDecimal validateAmount(BigDecimal value) {
        Objects.requireNonNull(value, "El monto es obligatorio");
        if (value.compareTo(MIN_AMOUNT) < 0 || value.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("El monto debe estar entre 100 y 1.000.000");
        }
        if (value.scale() > 2) {
            throw new IllegalArgumentException("El monto admite máximo dos decimales");
        }
        return value;
    }

    private static void validateTerm(int value) {
        if (value < MIN_TERM_MONTHS || value > MAX_TERM_MONTHS) {
            throw new IllegalArgumentException("El plazo debe estar entre 1 y 360 meses");
        }
    }
}

