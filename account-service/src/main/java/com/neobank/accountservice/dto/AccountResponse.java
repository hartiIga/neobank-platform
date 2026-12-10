package com.neobank.accountservice.dto;

import com.neobank.accountservice.enums.AccountStatus;

import java.math.BigDecimal;
import java.time.Instant;

// Output DTO: exposes only what the API contract promises
public record AccountResponse(
        String id,
        String accountNumber,
        String ownerName,
        BigDecimal balance,
        String currency,
        AccountStatus status,
        Instant createdAt
) {
}
