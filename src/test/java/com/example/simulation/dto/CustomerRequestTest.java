package com.example.simulation.dto;

import com.example.simulation.entity.State;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerRequestTest {
    private static Validator validator;
    private static ValidatorFactory validatorFactory;
    private static CustomerRequest.AddressRequest correctAddress;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();

        correctAddress = new CustomerRequest.AddressRequest(
            "Rua das Flores",
            123,
            "Centro",
            "13330000",
            "Indaiatuba",
            State.SP
        );
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidRequest() {
        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            correctAddress
        );

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectBlankCpf() {
        var request = new CustomerRequest(
            "   ",
            "Felipe Ferreira",
            correctAddress
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("must not be blank")
        ));
    }

    @Test
    void shouldRejectCpfWithMoreThan11Digits() {
        var request = new CustomerRequest(
            "123456789101",
            "Felipe Ferreira",
            correctAddress
        );

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
            "size must be between 11 and 11",
            violations.iterator().next().getMessage()
        );
    }

    @Test
    void shouldRejectCpfWithLessThan11Digits() {
        var request = new CustomerRequest(
            "1234567891",
            "Felipe Ferreira",
            correctAddress
        );

        var violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals(
            "size must be between 11 and 11",
            violations.iterator().next().getMessage()
        );
    }

    @Test
    void shouldRemoveDotsAndDashesFromCpf() {
        var request = new CustomerRequest(
            "123.456.789-03",
            "Felipe Ferreira",
            correctAddress
        );

        assertEquals("12345678903", request.cpf());
    }

    @Test
    void shouldKeepCpfWithoutFormatting() {
        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            correctAddress
        );

        assertEquals("12345678903", request.cpf());
    }

    @Test
    void shouldPreserveNullCpf() {
        var request = new CustomerRequest(
            null,
            "Felipe Ferreira",
            correctAddress
        );

        assertNull(request.cpf());
    }

    @Test
    void shouldRejectBlankName() {
        var request = new CustomerRequest(
            "12345678903",
            "",
            correctAddress
        );

        var violations = validator.validate(request);

        assertTrue(
            violations.stream()
                .anyMatch(v -> v.getMessage().equals("must not be blank"))
        );
    }

    @Test
    void shouldTrimName() {
        var request = new CustomerRequest(
            "12345678903",
            "  Felipe Ferreira  ",
            correctAddress
        );

        assertEquals("Felipe Ferreira", request.name());
    }

    @Test
    void shouldRejectNullNumber() {
        var address = new CustomerRequest.AddressRequest(
            "Rua das Flores",
            null,
            "Centro",
            "13330000",
            "Indaiatuba",
            State.SP
        );

        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            address
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("must not be null")
        ));
    }

    @Test
    void shouldRejectNonPositiveNumber() {
        CustomerRequest.AddressRequest address = new CustomerRequest.AddressRequest(
            "Rua das Flores",
            0,
            "Centro",
            "13330000",
            "Indaiatuba",
            State.SP
        );

        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            address
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("must be greater than 0")
        ));
    }

    @Test
    void shouldRejectNullAddress() {
        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            null
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("must not be null")
        ));
    }

    @Test
    void shouldTrimAddressFields() {
        var address = new CustomerRequest.AddressRequest(
            "  Rua das Flores  ",
            123,
            "  Centro  ",
            " 13330000 ",
            " Indaiatuba ",
            State.SP
        );

        assertEquals("Rua das Flores", address.street());
        assertEquals("Centro", address.neighborhood());
        assertEquals("13330000", address.postalCode());
        assertEquals("Indaiatuba", address.city());
    }

    @Test
    void shouldRejectInvalidStreet() {
        var address = new CustomerRequest.AddressRequest(
            "",
            123,
            "Centro",
            "13330000",
            "Indaiatuba",
            State.SP
        );

        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            address
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("must not be blank")
        ));
    }

    @Test
    void shouldRejectInvalidNeighborhood() {
        var address = new CustomerRequest.AddressRequest(
            "Rua das Flores",
            123,
            "",
            "13330000",
            "Indaiatuba",
            State.SP
        );

        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            address
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("must not be blank")
        ));
    }

    @Test
    void shouldRemoveHyphenFromPostalCode() {
        var address = new CustomerRequest.AddressRequest(
            "Rua das Flores",
            123,
            "Centro",
            "13330-000",
            "Indaiatuba",
            State.SP
        );

        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            address
        );

        assertEquals("13330000", request.address().postalCode());
    }

    @Test
    void shouldRejectInvalidPostalCode() {
        var address = new CustomerRequest.AddressRequest(
            "Rua das Flores",
            123,
            "Centro",
            "133300001",
            "Indaiatuba",
            State.SP
        );

        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            address
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("size must be between 8 and 8")
        ));
    }

    @Test
    void shouldRejectInvalidState() {
        var address = new CustomerRequest.AddressRequest(
            "Rua das Flores",
            123,
            "Centro",
            "13330-000",
            "Indaiatuba",
            null
        );

        var request = new CustomerRequest(
            "12345678903",
            "Felipe Ferreira",
            address
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("must not be null")
        ));
    }
}