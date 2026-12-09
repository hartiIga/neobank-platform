package com.neobank.accountservice.dto;

import com.neobank.accountservice.enums.AccountStatus;

import java.math.BigDecimal;

public record AccountResponse(
        String accountNumber,
        String ownerName,
        BigDecimal balance,
        String currency,
        AccountStatus status
) {
}
