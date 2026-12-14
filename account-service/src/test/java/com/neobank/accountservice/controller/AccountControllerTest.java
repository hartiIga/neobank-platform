package com.neobank.accountservice.controller;

import com.neobank.accountservice.dto.AccountResponse;
import com.neobank.accountservice.enums.AccountStatus;
import com.neobank.accountservice.exception.AccountNotFoundException;
import com.neobank.accountservice.exception.GlobalExceptionHandler;
import com.neobank.accountservice.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Boots ONLY the web MVC layer for AccountController + our GlobalExceptionHandler == RestControllerAdvice  (no DB!)
@WebMvcTest(AccountController.class)
@Import(GlobalExceptionHandler.class)
public class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc; //Spring's testing tool for simulating real HTTP requests without starting a real web server

    // Spring Boot 3.4+/4 replacement for deprecated @MockBean
    @MockitoBean
    private AccountService accountService;

    @Test
    void shouldReturn201AndLocationHeaderWhenCreatingValidAccount() throws Exception {
        AccountResponse created = new AccountResponse(
                "acc-123", "NB0000111122223333", "karim",
                new BigDecimal("100.00"), "EUR", AccountStatus.ACTIVE, Instant.now()
        );

        when(accountService.create(any())).thenReturn(created);

        mockMvc.perform(
                        post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "ownerName" : "karim",
                                    "initialBalance" : "100.00",
                                    "currency" : "EUR"
                                }
                                """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "http://localhost/api/v1/accounts/acc-123"))
            .andExpect(jsonPath("$.id").value("acc-123"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldReturn400ProblemDetailWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(
                    post("/api/v1/accounts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    """
                                    {
                                        "ownerName" : "",
                                        "initialBalance" : "-50",
                                        "currency" : "eu"
                                    }
                                    """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)) //check if spring a return a real ProblemDetail
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.fieldErrors.ownerName").exists())
                .andExpect(jsonPath("$.fieldErrors.initialBalance").exists())
                .andExpect(jsonPath("$.fieldErrors.currency").exists());
    }

    @Test
    void shouldReturn404WhenAccountNotFound() throws Exception {
        when(accountService.getById("acc-12345")).thenThrow(new AccountNotFoundException("acc-12345"));

        mockMvc.perform(get("/api/v1/accounts/acc-12345").contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isNotFound())
               .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
               .andExpect(jsonPath("$.title").value("Account Not Found"));
    }
}
