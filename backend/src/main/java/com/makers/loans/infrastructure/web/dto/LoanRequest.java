package com.makers.loans.infrastructure.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LoanRequest(
        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "100.00", message = "El monto mínimo es 100")
        @DecimalMax(value = "1000000.00", message = "El monto máximo es 1.000.000")
        @Digits(integer = 13, fraction = 2, message = "El monto admite máximo dos decimales")
        BigDecimal amount,

        @Min(value = 1, message = "El plazo mínimo es 1 mes")
        @Max(value = 360, message = "El plazo máximo es 360 meses")
        int termMonths
) {
}

