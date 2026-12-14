package com.neobank.accountservice.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException{

    public InsufficientFundsException(BigDecimal amount) {
        super("Account Dont have sufficient Funds to debit: " + amount);
    }
}
