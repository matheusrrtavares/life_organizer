package com.lifeorganizer.finance.dto.response;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlySummaryResponse(
        YearMonth month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance
) {
}
