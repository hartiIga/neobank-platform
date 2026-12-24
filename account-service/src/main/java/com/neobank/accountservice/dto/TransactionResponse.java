package com.neobank.accountservice.dto;

import com.neobank.accountservice.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        String id,
        String accountId,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String idempotencyKey,
        Instant createdAt
) {
}
