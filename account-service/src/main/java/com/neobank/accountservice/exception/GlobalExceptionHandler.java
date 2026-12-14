package com.neobank.accountservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

// Centralized error handling: keeps controllers 100% clean (no try/catch blocks in controllers!)
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 Not Found: requested resource does not exist
    @ExceptionHandler(AccountNotFoundException.class)
    public ProblemDetail handleAccountNotFoundException(AccountNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Account Not Found");

        // Unique URI identifying this error type (RFC 7807 standard)
        problem.setType(URI.create("https://api.neobank.com/errors/account-not-found"));
        problem.setProperty("timeStamp", Instant.now());
        return problem;
    }

    // 400 Bad Request: triggered automatically when @Valid fails on a request DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "One or More fields failed validation");
        problem.setTitle("Validation Error");
        problem.setType(URI.create("https://api.neobank.com/errors/validation-error"));
        problem.setProperty("timeStamp", Instant.now());

        // Collect all field-level validation messages so the frontend can highlight each form input
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        problem.setProperty("fieldErrors", fieldErrors);

        return problem;
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ProblemDetail handleInsufficientFundsException(InsufficientFundsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
        problem.setTitle("Insufficient Funds");
        problem.setType(URI.create("https://api.neobank.com/errors/insufficient-funds-error"));
        problem.setProperty("timeStamp", Instant.now());

        return problem;
    }

    @ExceptionHandler(AccountInactiveException.class)
    public ProblemDetail handleAccountInactiveException(AccountInactiveException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Account inactive");
        problem.setType(URI.create("https://api.neobank.com/errors/account-inactive-error"));
        problem.setProperty("timeStamp", Instant.now());

        return problem;
    }

    // 500 Internal Server Error: catch-all safety net for unexpected bugs
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {
        log.error("Unexpected error occurred", ex);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected internal error occurred. Please try again later.");
        problem.setTitle("Internal Server Error");
        problem.setType(URI.create("https://api.neobank.com/errors/internal-error"));
        problem.setProperty("timeStamp", Instant.now());

        return problem;
    }



}
