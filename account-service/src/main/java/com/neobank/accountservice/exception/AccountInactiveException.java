package com.neobank.accountservice.exception;

import com.neobank.accountservice.enums.AccountStatus;

public class AccountInactiveException extends RuntimeException{

    public AccountInactiveException(AccountStatus status) {
        super("the account is inactive, it's status is : " + status);
    }
}
