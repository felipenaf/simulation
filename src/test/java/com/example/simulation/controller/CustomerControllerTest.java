package com.example.simulation.controller;

import com.example.simulation.dto.CustomerPatchRequest;
import com.example.simulation.dto.CustomerRequest;
import com.example.simulation.dto.CustomerResponse;
import com.example.simulation.entity.State;
import com.example.simulation.exception.CustomerNotFoundException;
import com.example.simulation.exception.CustomerHaveSimulationsException;
import com.example.simulation.exception.CpfAlreadyAssociatedException;
import com.example.simulation.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void shouldRetrieveCustomer() throws Exception {
        CustomerResponse response = new CustomerResponse(
            "12345678908",
            "Felipe Ferreira",
            new CustomerResponse.AddressResponse(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        when(customerService.findById(1L))
            .thenReturn(response);

        mockMvc.perform(get("/customers/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cpf").value("12345678908"))
            .andExpect(jsonPath("$.name").value("Felipe Ferreira"))
            .andExpect(content().contentType("application/json"));

        verify(customerService).findById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenRetrievingCustomer() throws Exception {
        when(customerService.findById(1L))
            .thenThrow(CustomerNotFoundException.class);

        mockMvc.perform(get("/customers/1"))
            .andExpect(status().isNotFound());

        verify(customerService).findById(1L);
    }

    @Test
    void shouldRetrieveCustomers() throws Exception {
        CustomerResponse response = new CustomerResponse(
            "12345678908",
            "Felipe Ferreira",
            new CustomerResponse.AddressResponse(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        when(customerService.findAll(any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(response)));

        mockMvc.perform(get("/customers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].cpf").value("12345678908"))
            .andExpect(jsonPath("$.content[0].name").value("Felipe Ferreira"));

        verify(customerService).findAll(PageRequest.of(0, 10));
    }

    @Test
    void shouldCreateCustomer() throws Exception {
        CustomerResponse response = new CustomerResponse(
            "12345678908",
            "Felipe Ferreira",
            new CustomerResponse.AddressResponse(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        CustomerRequest request = new CustomerRequest(
            "12345678908",
            "Felipe Ferreira",
            new CustomerRequest.AddressRequest(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        when(customerService.save(any(CustomerRequest.class)))
            .thenReturn(response);

        mockMvc.perform(
            post("/customers")
                .content(new ObjectMapper().writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.cpf").value("12345678908"))
        .andExpect(jsonPath("$.name").value("Felipe Ferreira"));

        verify(customerService, times(1)).save(request);
    }

    @Test
    void shouldReturnConflictWhenCpfAlreadyExistsOnCreate() throws Exception {
        CustomerRequest request = new CustomerRequest(
            "12345678908",
            "Felipe Ferreira",
            new CustomerRequest.AddressRequest(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        when(customerService.save(any(CustomerRequest.class)))
            .thenThrow(CpfAlreadyAssociatedException.class);

        mockMvc.perform(
            post("/customers")
                .content(new ObjectMapper().writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isConflict());

        verify(customerService, times(1)).save(request);
    }

    @Test
    void shouldUpdateCustomerWithPatch() throws Exception {
        CustomerResponse response = new CustomerResponse(
            "12345678908",
            "Felipe Teste",
            new CustomerResponse.AddressResponse(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        CustomerPatchRequest request = new CustomerPatchRequest(
            null,
            "Felipe Teste",
            null
        );

        when(customerService.patch(eq(1L), any(CustomerPatchRequest.class)))
            .thenReturn(response);

        mockMvc.perform(
            patch("/customers/1")
                .content(new ObjectMapper().writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Felipe Teste"));

        verify(customerService, times(1)).patch(1L, request);
    }

    @Test
    void shouldReturnNotFoundWhenPatchingCustomer() throws Exception {
        CustomerPatchRequest request = new CustomerPatchRequest(
            null,
            "Felipe Teste",
            null
        );

        when(customerService.patch(eq(1L), any(CustomerPatchRequest.class)))
            .thenThrow(CustomerNotFoundException.class);

        mockMvc.perform(
            patch("/customers/1")
                .content(new ObjectMapper().writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isNotFound());

        verify(customerService, times(1)).patch(1L, request);
    }

    @Test
    void shouldReturnConflictWhenPatchingCustomer() throws Exception {
        CustomerPatchRequest request = new CustomerPatchRequest(
            null,
            "Felipe Teste",
            null
        );

        when(customerService.patch(eq(1L), any(CustomerPatchRequest.class)))
            .thenThrow(CpfAlreadyAssociatedException.class);

        mockMvc.perform(
            patch("/customers/1")
                .content(new ObjectMapper().writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isConflict());

        verify(customerService, times(1)).patch(1L, request);
    }

    @Test
    void shouldUpdateCustomerWithPut() throws Exception {
        CustomerResponse response = new CustomerResponse(
            "12345678908",
            "Felipe Ferreira",
            new CustomerResponse.AddressResponse(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        CustomerRequest request = new CustomerRequest(
            "12345678908",
            "Felipe Ferreira",
            new CustomerRequest.AddressRequest(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        when(customerService.put(eq(1L), any(CustomerRequest.class)))
            .thenReturn(response);

        mockMvc.perform(
            put("/customers/1")
                .content(new ObjectMapper().writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.cpf").value("12345678908"));

        verify(customerService, times(1)).put(1L, request);
    }

    @Test
    void shouldReturnNotFoundWhenPuttingCustomer() throws Exception {
        CustomerRequest request = new CustomerRequest(
            "12345678908",
            "Felipe Ferreira",
            new CustomerRequest.AddressRequest(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        when(customerService.put(eq(1L), any(CustomerRequest.class)))
            .thenThrow(CustomerNotFoundException.class);

        mockMvc.perform(
            put("/customers/1")
                .content(new ObjectMapper().writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isNotFound());

        verify(customerService, times(1)).put(1L, request);
    }

    @Test
    void shouldReturnConflictWhenPuttingCustomer() throws Exception {
        CustomerRequest request = new CustomerRequest(
            "12345678908",
            "Felipe Ferreira",
            new CustomerRequest.AddressRequest(
                "Rua das Flores",
                100,
                "Centro",
                "13330000",
                "Indaiatuba",
                State.SP
            )
        );

        when(customerService.put(eq(1L), any(CustomerRequest.class)))
            .thenThrow(CpfAlreadyAssociatedException.class);

        mockMvc.perform(
            put("/customers/1")
                .content(new ObjectMapper().writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isConflict());

        verify(customerService, times(1)).put(1L, request);
    }

    @Test
    void shouldDeleteCustomer() throws Exception {
        doNothing()
            .when(customerService).delete(1L);

        mockMvc.perform(delete("/customers/1"))
            .andExpect(status().isNoContent());

        verify(customerService, times(1)).delete(1L);
    }

    @Test
    void shouldReturnConflictWhenDeletingCustomer() throws Exception {
        doThrow(CustomerHaveSimulationsException.class)
            .when(customerService).delete(1L);

        mockMvc.perform(delete("/customers/1"))
            .andExpect(status().isConflict());

        verify(customerService, times(1)).delete(1L);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingCustomer() throws Exception {
        doThrow(CustomerNotFoundException.class)
            .when(customerService).delete(1L);

        mockMvc.perform(delete("/customers/1"))
            .andExpect(status().isNotFound());

        verify(customerService, times(1)).delete(1L);
    }
}
