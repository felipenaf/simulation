package com.example.simulation.service;

import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@AllArgsConstructor
public class SimulationInstallmentAmount {
    private BigDecimal amortizationAmount;
    private LocalDate dueDate;
    private BigDecimal interestAmount;
    private BigDecimal totalAmount;
    private BigDecimal outstandingBalance;
}