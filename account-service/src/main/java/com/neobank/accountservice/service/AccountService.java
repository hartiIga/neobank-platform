package com.neobank.accountservice.service;

import com.neobank.accountservice.dto.AccountRequest;
import com.neobank.accountservice.dto.AccountResponse;
import com.neobank.accountservice.entity.AccountEntity;
import com.neobank.accountservice.repository.AccountRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public ResponseEntity<AccountResponse> create(AccountRequest accountRequest) {
        AccountEntity accountEntity = new AccountEntity();






    }
}
