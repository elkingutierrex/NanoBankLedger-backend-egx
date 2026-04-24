package com.egx.nanobank.application.mapper;

import com.egx.nanobank.application.dto.WalletDto;
import com.egx.nanobank.domain.entity.Wallet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WalletMapper {

    @Mapping(target = "user", ignore = true)
    Wallet toEntity(WalletDto walletDto);
    
    WalletDto toDto(Wallet wallet);
    
    List<WalletDto> toDtoList(List<Wallet> wallets);
}
