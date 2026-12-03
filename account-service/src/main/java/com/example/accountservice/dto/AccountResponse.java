package com.example.accountservice.dto;

import com.example.accountservice.enums.AccountStatus;
import com.example.accountservice.validator.ValueOfEnum;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AccountResponse(
        String accountNumber,
        String ownerName,
        BigDecimal balance,
        String currency,
        AccountStatus status
) {
}
