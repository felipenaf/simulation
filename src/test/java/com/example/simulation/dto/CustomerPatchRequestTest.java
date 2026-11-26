package com.example.simulation.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerPatchRequestTest {
    private static Validator validator;
    private static ValidatorFactory validatorFactory;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldRemoveDotsAndDashesFromCpf() {
        var request = new CustomerPatchRequest(
            "123.456.789-03",
            null,
            null
        );

        assertEquals("12345678903", request.cpf());
    }

    @Test
    void shouldKeepCpfWithoutFormatting() {
        var request = new CustomerPatchRequest(
            "12345678903",
            null,
            null
        );

        assertEquals("12345678903", request.cpf());
    }

    @Test
    void shouldPreserveNullCpf() {
        var request = new CustomerPatchRequest(
            null,
            null,
            null
        );

        assertNull(request.cpf());
    }

    @Test
    void shouldTrimName() {
        var request = new CustomerPatchRequest(
            null,
            "  Felipe Ferreira  ",
            null
        );

        assertEquals("Felipe Ferreira", request.name());
    }

    @Test
    void shouldPreserveNullName() {
        var request = new CustomerPatchRequest(
            null,
            null,
            null
        );

        assertNull(request.name());
    }

    @Test
    void shouldTrimAddressFields() {
        var address = new CustomerPatchRequest.AddressRequest(
            "  Rua das Flores  ",
            null,
            "  Centro  ",
            " 13330000 ",
            " Indaiatuba ",
            null
        );

        assertEquals("Rua das Flores", address.street());
        assertEquals("Centro", address.neighborhood());
        assertEquals("13330000", address.postalCode());
        assertEquals("Indaiatuba", address.city());
    }

    @Test
    void shouldRemoveHyphenFromPostalCode() {
        var address = new CustomerPatchRequest.AddressRequest(
            null,
            null,
            null,
            "13330-000",
            null,
            null
        );

        assertEquals("13330000", address.postalCode());
    }

    @Test
    void shouldPreserveNullAddressFields() {
        var address = new CustomerPatchRequest.AddressRequest(
            null,
            null,
            null,
            null,
            null,
            null
        );

        assertNull(address.street());
        assertNull(address.number());
        assertNull(address.neighborhood());
        assertNull(address.postalCode());
        assertNull(address.city());
        assertNull(address.state());
    }

    @Test
    void shouldAcceptNullCpf() {
        var request = new CustomerPatchRequest(
            null,
            null,
            null
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectCpfWithLessThan11Characters() {
        var request = new CustomerPatchRequest(
            "1234567890",
            null,
            null
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("size must be between 11 and 11")
        ));
    }

    @Test
    void shouldRejectCpfWithMoreThan11Characters() {
        var request = new CustomerPatchRequest(
            "123456789012",
            null,
            null
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("size must be between 11 and 11")
        ));
    }

    @Test
    void shouldAcceptNullName() {
        var request = new CustomerPatchRequest(
            null,
            null,
            null
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNameWithMoreThan150Characters() {
        var request = new CustomerPatchRequest(
            null,
            "A".repeat(151),
            null
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("size must be between 0 and 150")
        ));
    }

    @Test
    void shouldAcceptBlankName() {
        var request = new CustomerPatchRequest(
            null,
            "   ",
            null
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectStreetWithMoreThan150Characters() {
        var address = new CustomerPatchRequest.AddressRequest(
            "A".repeat(151),
            null,
            null,
            null,
            null,
            null
        );

        var violations = validator.validate(
            new CustomerPatchRequest(null, null, address)
        );

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("size must be between 0 and 150")
        ));
    }

    @Test
    void shouldRejectNonPositiveNumber() {
        var address = new CustomerPatchRequest.AddressRequest(
            null,
            0,
            null,
            null,
            null,
            null
        );

        var violations = validator.validate(
            new CustomerPatchRequest(null, null, address)
        );

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("must be greater than 0")
        ));
    }

    @Test
    void shouldAcceptNullNumber() {
        var address = new CustomerPatchRequest.AddressRequest(
            null,
            null,
            null,
            null,
            null,
            null
        );

        var violations = validator.validate(
            new CustomerPatchRequest(null, null, address)
        );

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectNeighborhoodWithMoreThan100Characters() {
        var address = new CustomerPatchRequest.AddressRequest(
            null,
            null,
            "A".repeat(101),
            null,
            null,
            null
        );

        var violations = validator.validate(
            new CustomerPatchRequest(null, null, address)
        );

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("size must be between 0 and 100")
        ));
    }

    @Test
    void shouldRejectPostalCodeWithIncorrectLength() {
        var address = new CustomerPatchRequest.AddressRequest(
            null,
            null,
            null,
            "1234567",
            null,
            null
        );

        var violations = validator.validate(
            new CustomerPatchRequest(null, null, address)
        );

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("size must be between 8 and 8")
        ));
    }

    @Test
    void shouldRejectCityWithMoreThan100Characters() {
        var address = new CustomerPatchRequest.AddressRequest(
            null,
            null,
            null,
            null,
            "A".repeat(101),
            null
        );

        var violations = validator.validate(
            new CustomerPatchRequest(null, null, address)
        );

        assertTrue(violations.stream().anyMatch(
            v -> v.getMessage().equals("size must be between 0 and 100")
        ));
    }

    @Test
    void shouldAcceptEmptyPatchRequest() {
        var request = new CustomerPatchRequest(
            null,
            null,
            null
        );

        assertTrue(validator.validate(request).isEmpty());
    }
}