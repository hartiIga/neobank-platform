package com.example.accountservice.dto;

import com.example.accountservice.enums.AccountStatus;
import com.example.accountservice.validator.ValueOfEnum;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AccountRequest(

    @NotBlank(message = "accountNumber obligatoire")
    String accountNumber,

    @NotBlank(message = "ownerName obligatoire")
    @Max(value=100, message = "longeur ownerName est 100 caractères")
    String ownerName,

    @JsonSetter(nulls = Nulls.SKIP) //indique à Jackson d'ignorer la valeur si elle est nulle et utilise celle définie dans le constructeur
    BigDecimal balance,

    @Max(value = 3, message = "Max 3 lettres ISO")
    String currency,

    @NotBlank(message = "status obligatoire")
    @NotNull(message = "status obligatoire")
    @ValueOfEnum(enumClass = AccountStatus.class, message = "status invalide")
    AccountStatus status
) {

    public AccountRequest {
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
    }
}
