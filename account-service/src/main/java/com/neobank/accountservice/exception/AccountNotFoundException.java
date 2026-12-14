package com.neobank.accountservice.exception;

// Unchecked (RuntimeException) so Spring's @Transactional automatically rolls back if thrown
public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String id) {
        super("Account not found with id: " + id);
    }
}
