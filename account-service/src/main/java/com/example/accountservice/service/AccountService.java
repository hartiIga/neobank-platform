package com.example.accountservice.service;

import com.example.accountservice.dto.AccountRequest;
import com.example.accountservice.dto.AccountResponse;
import com.example.accountservice.entity.AccountEntity;
import com.example.accountservice.repository.AccountRepository;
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
