package com.example.accountservice.controller;

import com.example.accountservice.dto.AccountRequest;
import com.example.accountservice.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/account", "/api/v1/account/"})
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping()
    public ResponseEntity<String> CreateAccountRequest(@Valid @RequestBody AccountRequest accountDto) {
        return accountService.create(accountDto);
    }


}



