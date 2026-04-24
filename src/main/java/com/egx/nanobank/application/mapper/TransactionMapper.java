package com.egx.nanobank.application.mapper;

import com.egx.nanobank.application.dto.TransactionDto;
import com.egx.nanobank.domain.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(source = "wallet.id", target = "walletId")
    TransactionDto toDto(Transaction transaction);

    @Mapping(source = "walletId", target = "wallet.id")
    Transaction toEntity(TransactionDto transactionDto);

    List<TransactionDto> toDtoList(List<Transaction> transactions);
}
