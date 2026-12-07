package com.lifeorganizer.finance.service;

import com.lifeorganizer.finance.dto.response.MonthlySummaryResponse;
import com.lifeorganizer.finance.entity.FinancialTransaction;
import com.lifeorganizer.finance.enums.TransactionCategory;
import com.lifeorganizer.finance.enums.TransactionType;
import com.lifeorganizer.finance.repository.FinancialTransactionRepository;
import com.lifeorganizer.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinancialTransactionServiceTest {

    private static final YearMonth DECEMBER_2026 = YearMonth.of(2026, 12);

    @Mock
    private FinancialTransactionRepository transactionRepository;

    @InjectMocks
    private FinancialTransactionService transactionService;

    @Test
    void monthlySummaryShouldSumIncomeAndExpenseAndComputeBalance() {
        List<FinancialTransaction> transactionsInMonth = List.of(
                buildTransaction(TransactionType.INCOME, "5000.00"),
                buildTransaction(TransactionType.EXPENSE, "1200.50"),
                buildTransaction(TransactionType.EXPENSE, "300.00"));
        when(transactionRepository.findByTransactionDateBetweenOrderByTransactionDateDesc(
                DECEMBER_2026.atDay(1), DECEMBER_2026.atEndOfMonth())).thenReturn(transactionsInMonth);

        MonthlySummaryResponse summary = transactionService.getMonthlySummary(DECEMBER_2026);

        assertThat(summary.totalIncome()).isEqualByComparingTo("5000.00");
        assertThat(summary.totalExpense()).isEqualByComparingTo("1500.50");
        assertThat(summary.balance()).isEqualByComparingTo("3499.50");
    }

    @Test
    void monthlySummaryShouldReturnZerosWhenMonthHasNoTransactions() {
        when(transactionRepository.findByTransactionDateBetweenOrderByTransactionDateDesc(
                DECEMBER_2026.atDay(1), DECEMBER_2026.atEndOfMonth())).thenReturn(List.of());

        MonthlySummaryResponse summary = transactionService.getMonthlySummary(DECEMBER_2026);

        assertThat(summary.balance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void findByIdShouldThrowWhenTransactionDoesNotExist() {
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private FinancialTransaction buildTransaction(TransactionType type, String amount) {
        return new FinancialTransaction(type, TransactionCategory.OTHER, new BigDecimal(amount),
                LocalDate.of(2026, 12, 10), null);
    }
}
