package com.makers.loans.domain.port.out;

import com.makers.loans.domain.model.Loan;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanRepositoryPort {
    Loan save(Loan loan);
    Optional<Loan> findById(UUID id);
    Optional<Loan> findByIdForUpdate(UUID id);
    List<Loan> findByUserId(UUID userId);
    List<Loan> findAll();
    boolean existsByUserId(UUID userId);
    void deleteById(UUID id);
}
