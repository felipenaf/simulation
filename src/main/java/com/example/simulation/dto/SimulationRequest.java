package com.example.simulation.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record SimulationRequest(
    @NotNull
    @DecimalMin(value = "1000.00")
    @DecimalMax(value = "999999999.99")
    @Digits(integer = 11, fraction = 2)
    BigDecimal amount,

    @NotNull
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "999999999.99")
    @Digits(integer = 11, fraction = 2)
    BigDecimal assuranceAmount,

    @NotNull
    @Positive
    @Max(value = 420) // 35 years
    Integer months,

    @NotNull
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "99.99")
    @Digits(integer = 4, fraction = 2)
    BigDecimal interestRate
) {
}
