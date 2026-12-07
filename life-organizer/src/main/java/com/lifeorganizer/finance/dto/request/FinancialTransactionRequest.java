package com.lifeorganizer.finance.dto.request;

import com.lifeorganizer.finance.enums.TransactionCategory;
import com.lifeorganizer.finance.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialTransactionRequest(
        @NotNull TransactionType type,
        @NotNull TransactionCategory category,
        @NotNull @Positive BigDecimal amount,
        @NotNull LocalDate transactionDate,
        @Size(max = 255) String description
) {
}
