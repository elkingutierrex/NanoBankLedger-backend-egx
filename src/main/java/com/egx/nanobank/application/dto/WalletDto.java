package com.egx.nanobank.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletDto {
    private String id;
    private String name;
    private BigDecimal balance;
    private String currency;
    private LocalDateTime createdAt;
}
