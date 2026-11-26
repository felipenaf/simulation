package com.example.simulation.service;

import com.example.simulation.dto.SimulationRequest;
import com.example.simulation.dto.SimulationResponse;
import com.example.simulation.entity.Customer;
import com.example.simulation.entity.Simulation;
import com.example.simulation.exception.CustomerNotFoundException;
import com.example.simulation.repository.CustomerRepository;
import com.example.simulation.repository.SimulationRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SimulationServiceImpl implements SimulationService {
    private final SimulationRepository simulationRepository;
    private final CustomerRepository customerRepository;

    public SimulationServiceImpl(
        SimulationRepository simulationRepository,
        CustomerRepository customerRepository
    ) {
        this.simulationRepository = simulationRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public List<SimulationResponse> save(
        Long customerId,
        List<SimulationRequest> requests
    ) {
        if (customerId == null) {
            throw new IllegalArgumentException("customerId cannot be null");
        }

        if (requests == null) {
            throw new IllegalArgumentException("requests cannot be null");
        }

        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() ->
                new CustomerNotFoundException("Customer not found")
            );

        List<Simulation> simulations = requests.stream()
            .map(request ->
                Simulation.builder()
                    .customer(customer)
                    .amount(request.amount())
                    .assuranceAmount(request.assuranceAmount())
                    .months(request.months())
                    .interestRate(request.interestRate())
                    .build()
            ).toList();

        return simulationRepository
            .saveAll(simulations)
            .stream()
            .map(SimulationResponse::from)
            .toList();
    }

    @Override
    @Transactional
    public Page<SimulationResponse> findByCustomerId(
        Long customerId,
        Pageable pageable
    ) {
        if (customerId == null) {
            throw new IllegalArgumentException("customerId cannot be null");
        }

        if (pageable == null) {
            throw new IllegalArgumentException("pageable cannot be null");
        }

        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() ->
                new CustomerNotFoundException("Customer not found")
            );

        return simulationRepository
            .findByCustomer(customer, pageable)
            .map(SimulationResponse::from);
    }

    // TODO
    // Create a method that calculates the first installment of a simulation with the following information:
    // Due date: 1 month after the simulation date
    // Amortization amount: requested amount / number of months
    // Interest amount: requested amount * interest rate
    // Total installment amount: amortization amount + interest amount
    // Outstanding balance: requested amount - amortization amount
    public SimulationInstallmentAmount calculateInstallment(Simulation simulation) {
        return null;
    }
}
