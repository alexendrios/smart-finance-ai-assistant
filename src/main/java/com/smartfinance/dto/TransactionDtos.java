package com.smartfinance.dto;

import com.smartfinance.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionDtos {

    public record TransactionRequest(
            @NotNull(message = "O tipo é obrigatório (INCOME ou EXPENSE)") TransactionType type,
            @NotBlank(message = "A descrição é obrigatória") String description,
            @NotBlank(message = "A categoria é obrigatória") String category,
            @NotNull @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero") BigDecimal amount,
            @NotNull(message = "A data é obrigatória") LocalDate date
    ) {}

    public record TransactionResponse(
            Long id,
            TransactionType type,
            String description,
            String category,
            BigDecimal amount,
            LocalDate date
    ) {}
}
