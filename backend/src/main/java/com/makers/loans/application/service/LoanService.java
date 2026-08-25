package com.makers.loans.application.service;

import com.makers.loans.application.exception.ForbiddenOperationException;
import com.makers.loans.application.exception.ResourceNotFoundException;
import com.makers.loans.domain.model.Actor;
import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.model.LoanStatus;
import com.makers.loans.domain.port.in.LoanUseCase;
import com.makers.loans.domain.port.out.LoanRepositoryPort;
import com.makers.loans.domain.port.out.UserRepositoryPort;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LoanService implements LoanUseCase {
    private final LoanRepositoryPort loans;
    private final UserRepositoryPort users;
    private final Clock clock;

    public LoanService(LoanRepositoryPort loans, UserRepositoryPort users, Clock clock) {
        this.loans = loans;
        this.users = users;
        this.clock = clock;
    }

    @Override
    @Transactional
    @InvalidateLoanCaches
    public Loan request(Actor actor, BigDecimal amount, int termMonths) {
        if (users.findById(actor.userId()).isEmpty()) {
            throw new ResourceNotFoundException("El usuario autenticado ya no existe");
        }
        return loans.save(Loan.request(actor.userId(), amount, termMonths, Instant.now(clock)));
    }

    @Override
    @Cacheable(cacheNames = "loanByActor", key = "#actor.userId() + ':' + #actor.role() + ':' + #loanId")
    public Loan get(Actor actor, UUID loanId) {
        Loan loan = find(loanId);
        ensureCanAccess(actor, loan);
        return loan;
    }

    @Override
    @Cacheable(cacheNames = "loansByActor", key = "#actor.userId() + ':' + #actor.role()")
    public List<Loan> list(Actor actor) {
        return actor.isAdmin() ? loans.findAll() : loans.findByUserId(actor.userId());
    }

    @Override
    @Transactional
    @InvalidateLoanCaches
    public Loan update(Actor actor, UUID loanId, BigDecimal amount, int termMonths) {
        Loan current = find(loanId);
        ensureCanAccess(actor, current);
        return loans.save(current.revise(amount, termMonths));
    }

    @Override
    @Transactional
    @InvalidateLoanCaches
    public Loan decide(Actor actor, UUID loanId, LoanStatus decision) {
        if (!actor.isAdmin()) {
            throw new ForbiddenOperationException("Solo un administrador puede decidir préstamos");
        }
        Loan locked = loans.findByIdForUpdate(loanId)
                .orElseThrow(() -> notFound(loanId));
        return loans.save(locked.decide(decision, Instant.now(clock)));
    }

    @Override
    @Transactional
    @InvalidateLoanCaches
    public void delete(Actor actor, UUID loanId) {
        Loan current = find(loanId);
        ensureCanAccess(actor, current);
        if (current.status() != LoanStatus.PENDING) {
            throw new IllegalStateException("No se elimina un préstamo decidido porque forma parte de la trazabilidad");
        }
        loans.deleteById(loanId);
    }

    private Loan find(UUID loanId) {
        return loans.findById(loanId).orElseThrow(() -> notFound(loanId));
    }

    private void ensureCanAccess(Actor actor, Loan loan) {
        if (!actor.isAdmin() && !loan.userId().equals(actor.userId())) {
            throw new ForbiddenOperationException("No puedes consultar o modificar préstamos de otro usuario");
        }
    }

    private ResourceNotFoundException notFound(UUID loanId) {
        return new ResourceNotFoundException("No existe el préstamo " + loanId);
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "loanByActor", allEntries = true),
            @CacheEvict(cacheNames = "loansByActor", allEntries = true)
    })
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    private @interface InvalidateLoanCaches {
    }
}
