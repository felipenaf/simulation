package com.example.simulation.dto;

import com.example.simulation.entity.State;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
    @NotBlank
    @Size(min = 11, max = 11)
    String cpf,

    @NotBlank
    @Size(max = 150)
    String name,

    @NotNull
    @Valid
    AddressRequest address
) {
    public CustomerRequest {
        cpf = cpf == null ? null : cpf.replaceAll("[.-]", "").trim();
        name = name == null ? null : name.trim();
    }

    public record AddressRequest(
        @NotBlank
        @Size(max = 150)
        String street,

        @NotNull
        @Positive
        Integer number,

        @NotBlank
        @Size(max = 100)
        String neighborhood,

        @NotBlank
        @Size(min = 8, max = 8)
        String postalCode,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotNull
        State state
    ) {
        public AddressRequest {
            street = street == null ? null : street.trim();
            neighborhood = neighborhood == null ? null : neighborhood.trim();
            postalCode = postalCode == null ? null : postalCode.replace("-", "").trim();
            city = city == null ? null : city.trim();
        }
    }
}