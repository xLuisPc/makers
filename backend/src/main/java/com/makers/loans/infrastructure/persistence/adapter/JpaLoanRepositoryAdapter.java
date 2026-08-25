package com.makers.loans.infrastructure.persistence.adapter;

import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.port.out.LoanRepositoryPort;
import com.makers.loans.infrastructure.persistence.entity.LoanJpaEntity;
import com.makers.loans.infrastructure.persistence.repository.SpringDataLoanRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaLoanRepositoryAdapter implements LoanRepositoryPort {
    private final SpringDataLoanRepository repository;

    public JpaLoanRepositoryAdapter(SpringDataLoanRepository repository) {
        this.repository = repository;
    }

    @Override
    public Loan save(Loan loan) {
        return toDomain(repository.save(toEntity(loan)));
    }

    @Override
    public Optional<Loan> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Loan> findByIdForUpdate(UUID id) {
        return repository.findByIdForUpdate(id).map(this::toDomain);
    }

    @Override
    public List<Loan> findByUserId(UUID userId) {
        return repository.findAllByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Loan> findAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByUserId(UUID userId) {
        return repository.existsByUserId(userId);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    private LoanJpaEntity toEntity(Loan loan) {
        return new LoanJpaEntity(loan.id(), loan.userId(), loan.amount(), loan.termMonths(), loan.status(),
                loan.createdAt(), loan.decidedAt(), loan.version());
    }

    private Loan toDomain(LoanJpaEntity entity) {
        return new Loan(entity.getId(), entity.getUserId(), entity.getAmount(), entity.getTermMonths(),
                entity.getStatus(), entity.getCreatedAt(), entity.getDecidedAt(), entity.getVersion());
    }
}
