package com.neobank.accountservice.mapper;

import com.neobank.accountservice.dto.AccountResponse;
import com.neobank.accountservice.entity.AccountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

// componentModel = SPRING tells MapStruct to annotate the generated AccountMapperImpl with @Component
// so Spring can inject it into AccountService via constructor injection
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountMapper {

    // MapStruct generates the implementation at compile time (zero reflection, ultra fast!)
    // It automatically maps matching fields: id, accountNumber, ownerName, balance, currency, status, createdAt
    AccountResponse toResponse(AccountEntity entity);
    List<AccountResponse> toResponse(List<AccountEntity> entities);
}
