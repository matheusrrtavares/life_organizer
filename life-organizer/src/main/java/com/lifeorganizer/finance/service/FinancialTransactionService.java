package com.lifeorganizer.finance.service;

import com.lifeorganizer.finance.dto.request.FinancialTransactionRequest;
import com.lifeorganizer.finance.dto.response.FinancialTransactionResponse;
import com.lifeorganizer.finance.dto.response.MonthlySummaryResponse;
import com.lifeorganizer.finance.entity.FinancialTransaction;
import com.lifeorganizer.finance.enums.TransactionType;
import com.lifeorganizer.finance.repository.FinancialTransactionRepository;
import com.lifeorganizer.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@Service
public class FinancialTransactionService {

    private static final String RESOURCE_NAME = "Financial transaction";

    private final FinancialTransactionRepository transactionRepository;

    public FinancialTransactionService(FinancialTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public FinancialTransactionResponse create(FinancialTransactionRequest request) {
        FinancialTransaction transaction = new FinancialTransaction(
                request.type(), request.category(), request.amount(), request.transactionDate(), request.description());
        return FinancialTransactionResponse.fromEntity(transactionRepository.save(transaction));
    }

    @Transactional(readOnly = true)
    public List<FinancialTransactionResponse> findAll(YearMonth month) {
        List<FinancialTransaction> transactions = month == null
                ? transactionRepository.findAllByOrderByTransactionDateDesc()
                : findTransactionsInMonth(month);
        return transactions.stream().map(FinancialTransactionResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public FinancialTransactionResponse findById(Long transactionId) {
        return FinancialTransactionResponse.fromEntity(getExistingTransaction(transactionId));
    }

    @Transactional
    public FinancialTransactionResponse update(Long transactionId, FinancialTransactionRequest request) {
        FinancialTransaction transaction = getExistingTransaction(transactionId);
        transaction.updateDetails(
                request.type(), request.category(), request.amount(), request.transactionDate(), request.description());
        return FinancialTransactionResponse.fromEntity(transaction);
    }

    @Transactional
    public void delete(Long transactionId) {
        transactionRepository.delete(getExistingTransaction(transactionId));
    }

    @Transactional(readOnly = true)
    public MonthlySummaryResponse getMonthlySummary(YearMonth month) {
        List<FinancialTransaction> transactionsInMonth = findTransactionsInMonth(month);
        BigDecimal totalIncome = sumAmountsByType(transactionsInMonth, TransactionType.INCOME);
        BigDecimal totalExpense = sumAmountsByType(transactionsInMonth, TransactionType.EXPENSE);
        return new MonthlySummaryResponse(month, totalIncome, totalExpense, totalIncome.subtract(totalExpense));
    }

    private List<FinancialTransaction> findTransactionsInMonth(YearMonth month) {
        return transactionRepository.findByTransactionDateBetweenOrderByTransactionDateDesc(
                month.atDay(1), month.atEndOfMonth());
    }

    private BigDecimal sumAmountsByType(List<FinancialTransaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .map(FinancialTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private FinancialTransaction getExistingTransaction(Long transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, transactionId));
    }
}
