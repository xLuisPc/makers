package com.makers.loans.application.service;

import com.makers.loans.application.exception.ForbiddenOperationException;
import com.makers.loans.domain.model.Actor;
import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.model.LoanStatus;
import com.makers.loans.domain.model.Role;
import com.makers.loans.domain.port.out.LoanRepositoryPort;
import com.makers.loans.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-24T12:00:00Z");

    @Mock
    private LoanRepositoryPort loans;
    @Mock
    private UserRepositoryPort users;
    private LoanService service;

    @BeforeEach
    void setUp() {
        service = new LoanService(loans, users, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void adminDecisionReadsLoanWithWriteLockAndApprovesIt() {
        UUID loanId = UUID.randomUUID();
        Loan pending = new Loan(loanId, UUID.randomUUID(), new BigDecimal("8000.00"), 36,
                LoanStatus.PENDING, NOW.minusSeconds(300), null, 0L);
        when(loans.findByIdForUpdate(loanId)).thenReturn(Optional.of(pending));
        when(loans.save(org.mockito.ArgumentMatchers.any(Loan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Loan result = service.decide(new Actor(UUID.randomUUID(), Role.ADMIN), loanId, LoanStatus.APPROVED);

        assertThat(result.status()).isEqualTo(LoanStatus.APPROVED);
        assertThat(result.decidedAt()).isEqualTo(NOW);
        verify(loans).findByIdForUpdate(loanId);
    }

    @Test
    void userCannotCallDecisionUseCaseEvenOutsideHttpAdapter() {
        UUID loanId = UUID.randomUUID();

        assertThatThrownBy(() -> service.decide(
                new Actor(UUID.randomUUID(), Role.USER), loanId, LoanStatus.REJECTED))
                .isInstanceOf(ForbiddenOperationException.class);

        verify(loans, never()).findByIdForUpdate(loanId);
    }

    @Test
    void userCannotReadSomeoneElsesLoan() {
        UUID loanId = UUID.randomUUID();
        Loan pending = new Loan(loanId, UUID.randomUUID(), new BigDecimal("500.00"), 6,
                LoanStatus.PENDING, NOW, null, 0L);
        when(loans.findById(loanId)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> service.get(new Actor(UUID.randomUUID(), Role.USER), loanId))
                .isInstanceOf(ForbiddenOperationException.class);
    }
}

