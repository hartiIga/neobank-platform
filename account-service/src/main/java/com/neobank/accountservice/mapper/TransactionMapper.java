package com.neobank.accountservice.mapper;

import com.neobank.accountservice.dto.TransactionResponse;
import com.neobank.accountservice.entity.TransactionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TransactionMapper {
    // Tells MapStruct to read entity.getAccount().getId() into response.accountId()
    @Mapping(source = "account.id", target = "accountId")
    TransactionResponse toResponse(TransactionEntity entity);

    List<TransactionResponse> toResponse(List<TransactionEntity> entities);
}
