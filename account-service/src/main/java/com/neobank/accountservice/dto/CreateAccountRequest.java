package com.neobank.accountservice.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// Java 21 Record: immutable, concise, ideal for API DTOs
public record CreateAccountRequest(

    @NotBlank(message = "ownerName is required")
    // @Max(value=100, message = "longeur ownerName est 100 caractères") // @Max only works on numbers and crashes on String
    @Size(max = 100, message = "ownerName must not exceed 100 characters")// @Size validates String length (unlike @Max which only works on numbers!)
    String ownerName,

    @JsonSetter(nulls = Nulls.SKIP) //indique à Jackson d'ignorer la valeur si elle est nulle et utilise celle définie dans le constructeur
    // Optional on creation (defaults to 0 in compact constructor), but cannot be negative
    @PositiveOrZero(message = "initialBalance must be zero or positive")
    BigDecimal initialBalance,

    @NotBlank(message = "currency is required")
    // Enforces strict 3-letter uppercase ISO 4217 code (EUR, USD, MAD...)
    @Pattern(regexp = "^[A-Z]{3}$", message = "currency must be a 3-letter uppercase ISO code (e.g. EUR)")
    String currency
) {
    // Compact constructor: runs automatically whenever AccountRequest is instantiated (including by Jackson)
    public CreateAccountRequest {
        if (initialBalance == null) {
            initialBalance = BigDecimal.ZERO;
        }
    }
}
