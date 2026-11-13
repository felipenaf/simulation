package com.example.simulation.dto;

import com.example.simulation.entity.Simulation;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonPropertyOrder({
    "dateTime",
    "amount",
    "assuranceAmount",
    "months",
    "interestRate"
})
public record SimulationResponse(
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime dateTime,
    BigDecimal amount,
    BigDecimal assuranceAmount,
    Integer months,
    BigDecimal interestRate
) {
    public static SimulationResponse from(Simulation simulation) {
        return new SimulationResponse(
            simulation.getDateTime(),
            simulation.getAmount(),
            simulation.getAssuranceAmount(),
            simulation.getMonths(),
            simulation.getInterestRate()
        );
    }
}