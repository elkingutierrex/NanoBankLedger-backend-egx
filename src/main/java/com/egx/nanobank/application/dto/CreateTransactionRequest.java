package com.egx.nanobank.application.dto;

import com.egx.nanobank.domain.entity.TransactionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateTransactionRequest {
    @NotBlank(message = "El ID de la billetera es obligatorio")
    private String walletId;
    
    @NotNull(message = "El monto es obligatorio")
    @Min(value = 0, message = "El monto debe ser positivo")
    private BigDecimal amount;
    
    @NotNull(message = "El tipo de transacción es obligatorio")
    private TransactionType type;
    
    @NotBlank(message = "La categoría es obligatoria")
    private String category;
    
    private String description;
    
    private LocalDateTime date;
}
