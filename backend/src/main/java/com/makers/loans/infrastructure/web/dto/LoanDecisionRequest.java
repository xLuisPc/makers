package com.makers.loans.infrastructure.web.dto;

import com.makers.loans.domain.model.LoanStatus;
import jakarta.validation.constraints.NotNull;

public record LoanDecisionRequest(
        @NotNull(message = "La decisión es obligatoria")
        LoanStatus status
) {
}

