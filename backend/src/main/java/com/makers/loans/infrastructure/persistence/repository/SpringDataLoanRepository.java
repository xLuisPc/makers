package com.makers.loans.infrastructure.persistence.repository;

import com.makers.loans.infrastructure.persistence.entity.LoanJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataLoanRepository extends JpaRepository<LoanJpaEntity, UUID> {
    List<LoanJpaEntity> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    List<LoanJpaEntity> findAllByOrderByCreatedAtDesc();
    boolean existsByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select loan from LoanJpaEntity loan where loan.id = :id")
    Optional<LoanJpaEntity> findByIdForUpdate(@Param("id") UUID id);
}

