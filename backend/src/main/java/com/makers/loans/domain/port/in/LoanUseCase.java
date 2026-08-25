package com.makers.loans.domain.port.in;

import com.makers.loans.domain.model.Actor;
import com.makers.loans.domain.model.Loan;
import com.makers.loans.domain.model.LoanStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface LoanUseCase {
    Loan request(Actor actor, BigDecimal amount, int termMonths);
    Loan get(Actor actor, UUID loanId);
    List<Loan> list(Actor actor);
    Loan update(Actor actor, UUID loanId, BigDecimal amount, int termMonths);
    Loan decide(Actor actor, UUID loanId, LoanStatus decision);
    void delete(Actor actor, UUID loanId);
}
