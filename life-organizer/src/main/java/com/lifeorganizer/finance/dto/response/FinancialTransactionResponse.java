package com.lifeorganizer.finance.dto.response;

import com.lifeorganizer.finance.entity.FinancialTransaction;
import com.lifeorganizer.finance.enums.TransactionCategory;
import com.lifeorganizer.finance.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialTransactionResponse(
        Long id,
        TransactionType type,
        TransactionCategory category,
        BigDecimal amount,
        LocalDate transactionDate,
        String description
) {
    public static FinancialTransactionResponse fromEntity(FinancialTransaction transaction) {
        return new FinancialTransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getCategory(),
                transaction.getAmount(),
                transaction.getTransactionDate(),
                transaction.getDescription()
        );
    }
}
