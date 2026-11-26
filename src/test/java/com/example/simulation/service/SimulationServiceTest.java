package com.example.simulation.service;

import com.example.simulation.dto.SimulationRequest;
import com.example.simulation.dto.SimulationResponse;
import com.example.simulation.entity.Customer;
import com.example.simulation.entity.Simulation;
import com.example.simulation.exception.CustomerNotFoundException;
import com.example.simulation.repository.CustomerRepository;
import com.example.simulation.repository.SimulationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SimulationServiceTest {
    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private SimulationRepository simulationRepository;

    @InjectMocks
    private SimulationServiceImpl simulationService;

    @Captor
    private ArgumentCaptor<List<Simulation>> simulationsCaptor;

    @Test
    void shouldSaveSimulation() {
        List<SimulationRequest> requests = IntStream.range(0, 1)
            .mapToObj(i -> new SimulationRequest(
                new BigDecimal("30000").add(new BigDecimal(i)),
                new BigDecimal("50000.50"),
                420,
                new BigDecimal("2.5")
            )).toList();

        Customer customer = new Customer();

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

        when(customerRepository.findById(1L))
            .thenReturn(Optional.of(customer));

        when(simulationRepository.saveAll(anyList()))
            .thenReturn(simulations);

        List<SimulationResponse> response =
            simulationService.save(1L, requests);

        assertEquals(1, response.size());
        assertEquals(new BigDecimal("30000"), response.getFirst().amount());

        verify(customerRepository).findById(1L);
        verify(simulationRepository).saveAll(anyList());
    }

    @Test
    void shouldSaveSimulations() {
        List<SimulationRequest> requests = IntStream.range(0, 3)
            .mapToObj(i -> new SimulationRequest(
                new BigDecimal("30000").add(new BigDecimal(i)),
                new BigDecimal("50000.50"),
                420,
                new BigDecimal("2.5")
            )).toList();

        Customer customer = new Customer();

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

        when(customerRepository.findById(1L))
            .thenReturn(Optional.of(customer));

        when(simulationRepository.saveAll(anyList()))
            .thenReturn(simulations);

        List<SimulationResponse> response = simulationService.save(1L, requests);

        assertEquals(3, response.size());
        assertEquals(new BigDecimal("30000"), response.get(0).amount());
        assertEquals(new BigDecimal("30001"), response.get(1).amount());
        assertEquals(new BigDecimal("30002"), response.get(2).amount());

        verify(customerRepository).findById(1L);
        verify(simulationRepository).saveAll(simulationsCaptor.capture());

        List<List<Simulation>> capturedValues = simulationsCaptor.getAllValues();
        assertEquals(1, capturedValues.size());

        List<Simulation> simulationsSalvas = capturedValues.getFirst();
        assertEquals(3, simulationsSalvas.size());

        assertEquals(
            new BigDecimal("30000"),
            simulationsSalvas.get(0).getAmount()
        );

        assertEquals(
            new BigDecimal("30001"),
            simulationsSalvas.get(1).getAmount()
        );

        assertEquals(
            new BigDecimal("30002"),
            simulationsSalvas.get(2).getAmount()
        );
    }

    @Test
    void shouldSaveSimpleSimulations() {
        Customer customer = new Customer();
        List<SimulationRequest> requests = IntStream.range(0, 3)
            .mapToObj(i -> new SimulationRequest(
                new BigDecimal("30000").add(new BigDecimal(i)),
                new BigDecimal("50000.50"),
                420,
                new BigDecimal("2.5")
            )).toList();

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

        when(customerRepository.findById(1L))
            .thenReturn(Optional.of(customer));

        when(simulationRepository.saveAll(anyList()))
            .thenReturn(simulations);

        List<SimulationResponse> response = simulationService.save(1L, requests);

        assertNotNull(response);
        assertEquals(3, response.size());
        assertEquals(new BigDecimal("30000"), response.get(0).amount());
        assertEquals(new BigDecimal("30001"), response.get(1).amount());
        assertEquals(new BigDecimal("30002"), response.get(2).amount());

        verify(customerRepository).findById(1L);
        verify(simulationRepository).saveAll(anyList());
    }

    @Test
    void shouldThrowCustomerNotFoundExceptionWhenSavingSimulation() {
        List<SimulationRequest> requests = IntStream.range(0, 1)
            .mapToObj(i -> new SimulationRequest(
                new BigDecimal("30000").add(new BigDecimal(i)),
                new BigDecimal("50000.50"),
                420,
                new BigDecimal("2.5")
            )).toList();

        when(customerRepository.findById(1L))
            .thenReturn(Optional.empty());

        assertThrows(
            CustomerNotFoundException.class,
            () -> simulationService.save(1L, requests)
        );

        verify(simulationRepository, never()).saveAll(anyList());
    }

    @Test
    void shouldThrowCustomerNotFoundExceptionWhenSavingSimulationWithEmptyRequests() {
        when(customerRepository.findById(1L))
            .thenReturn(Optional.empty());

        assertThrows(
            CustomerNotFoundException.class,
            () -> simulationService.save(1L, List.of())
        );

        verify(simulationRepository, never()).saveAll(anyList());
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenSavingSimulationWithNullRequests() {
        assertThrows(
            IllegalArgumentException.class,
            () -> simulationService.save(1L, null)
        );
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenSavingSimulationWithNullCustomerId() {
        assertThrows(
            IllegalArgumentException.class,
            () -> simulationService.save(null, List.of())
        );
    }

    @Test
    void shouldRetrieveSimulations() {
        Customer customer = new Customer();
        List<Simulation> simulations = IntStream.range(0, 10)
            .mapToObj(i ->
                Simulation.builder()
                    .customer(customer)
                    .amount(new BigDecimal("30000").add(new BigDecimal(i)))
                    .assuranceAmount(new BigDecimal("50000.50"))
                    .months(420)
                    .interestRate(new BigDecimal("2.5"))
                    .build()
            ).toList();

        when(customerRepository.findById(1L))
            .thenReturn(Optional.of(customer));

        Pageable pageable = PageRequest.of(0, 2);

        when(simulationRepository.findByCustomer(eq(customer), any(PageRequest.class)))
            .thenReturn(new PageImpl<>(
                simulations.subList(0, 2),
                pageable,
                simulations.size()
            ));

        Page<SimulationResponse> response = simulationService.findByCustomerId(
            1L,
            pageable
        );

        assertEquals(5, response.getTotalPages());
        assertEquals(new BigDecimal("30000"), response.getContent().get(0).amount());
        assertEquals(new BigDecimal("30001"), response.getContent().get(1).amount());

        verify(customerRepository).findById(1L);
        verify(simulationRepository).findByCustomer(customer, pageable);
    }

    @Test
    void shouldReturnEmptyListWhenRetrievingSimulations() {
        Customer customer = new Customer();

        when(customerRepository.findById(1L))
            .thenReturn(Optional.of(customer));

        Pageable pageable = PageRequest.of(0, 1);

        when(simulationRepository.findByCustomer(eq(customer), any(PageRequest.class)))
            .thenReturn(new PageImpl<>(
                List.of(),
                pageable,
                0
            ));

        Page<SimulationResponse> response = simulationService.findByCustomerId(
            1L,
            pageable
        );

        assertEquals(0, response.getTotalPages());
        assertEquals(0, response.getTotalElements());
        assertTrue(response.isFirst());
        assertTrue(response.isLast());
        assertTrue(response.isEmpty());

        verify(customerRepository).findById(1L);
        verify(simulationRepository).findByCustomer(customer, pageable);
    }

    @Test
    void shouldThrowCustomerNotFoundExceptionWhenRetrievingSimulations() {
        assertThrows(
            CustomerNotFoundException.class,
            () -> simulationService.findByCustomerId(1L, PageRequest.of(0, 10))
        );
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenRetrievingSimulationsWithNullPageable() {
        assertThrows(
            IllegalArgumentException.class,
            () -> simulationService.findByCustomerId(1L, null)
        );
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenRetrievingSimulationsWithNullCustomerId() {
        assertThrows(
            IllegalArgumentException.class,
            () -> simulationService.findByCustomerId(null, PageRequest.of(0, 10))
        );
    }
}
