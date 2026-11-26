package com.example.simulation.dto;

import com.example.simulation.entity.State;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CustomerPatchRequest(
    @Size(min = 11, max = 11)
    String cpf,

    @Size(max = 150)
    String name,

    @Valid
    AddressRequest address
) {
    public CustomerPatchRequest {
        cpf = cpf == null ? null : cpf.replaceAll("[.-]", "").trim();
        name = name == null ? null : name.trim();
    }

    public record AddressRequest(
        @Size(max = 150)
        String street,

        @Positive
        Integer number,

        @Size(max = 100)
        String neighborhood,

        @Size(min = 8, max = 8)
        String postalCode,

        @Size(max = 100)
        String city,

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