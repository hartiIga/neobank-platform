package com.neobank.accountservice.controller;

import com.neobank.accountservice.dto.AccountResponse;
import com.neobank.accountservice.dto.CreateAccountRequest;
import com.neobank.accountservice.dto.MoneyOperationRequest;
import com.neobank.accountservice.dto.TransactionResponse;
import com.neobank.accountservice.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping({"/api/v1/accounts"}) //ALWAYS Plural
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping()
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        AccountResponse accountCreated = accountService.create(request);

        //HTTP standard: HTTP 201 Created with Location header + JSON body
        // Builds the Location header dynamically
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest() // 1. Grabs the current request URL: "http://localhost:8080/api/v1/accounts"
                .path("/{id}") //2.Appends a path template:"http://localhost:8080/api/v1/accounts/{id}"
                .buildAndExpand(accountCreated.id())// 3. Replaces {id} with the new account's ID (and safely URL-encodes it)
                .toUri();// 4. Converts the result into a java.net.URI object

        // HTTP 201 Created with Location header + JSON body
        return ResponseEntity.created(location).body(accountCreated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable String id) {
        return ResponseEntity.ok(accountService.getById(id));
    }

    @GetMapping()
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAll());
    }

    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @PathVariable String accountId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody MoneyOperationRequest request) {

        return ResponseEntity.ok(accountService.deposit(accountId, request.amount(), idempotencyKey));
    }

    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable String accountId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody MoneyOperationRequest request) {

        return ResponseEntity.ok(accountService.withdraw(accountId, request.amount(), idempotencyKey));
    }

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<List<TransactionResponse>>    getTransactions(@PathVariable String accountId) {

        return ResponseEntity.ok(accountService.getTransactions(accountId));
    }


}



