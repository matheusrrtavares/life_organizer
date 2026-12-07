package com.lifeorganizer.finance.controller;

import com.lifeorganizer.finance.dto.request.FinancialTransactionRequest;
import com.lifeorganizer.finance.dto.response.FinancialTransactionResponse;
import com.lifeorganizer.finance.dto.response.MonthlySummaryResponse;
import com.lifeorganizer.finance.service.FinancialTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/finance")
public class FinancialTransactionController {

    private final FinancialTransactionService transactionService;

    public FinancialTransactionController(FinancialTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public FinancialTransactionResponse create(@Valid @RequestBody FinancialTransactionRequest request) {
        return transactionService.create(request);
    }

    @GetMapping("/transactions")
    public List<FinancialTransactionResponse> findAll(@RequestParam(required = false) YearMonth month) {
        return transactionService.findAll(month);
    }

    @GetMapping("/transactions/{transactionId}")
    public FinancialTransactionResponse findById(@PathVariable Long transactionId) {
        return transactionService.findById(transactionId);
    }

    @PutMapping("/transactions/{transactionId}")
    public FinancialTransactionResponse update(@PathVariable Long transactionId,
                                               @Valid @RequestBody FinancialTransactionRequest request) {
        return transactionService.update(transactionId, request);
    }

    @DeleteMapping("/transactions/{transactionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long transactionId) {
        transactionService.delete(transactionId);
    }

    @GetMapping("/summary")
    public MonthlySummaryResponse getMonthlySummary(@RequestParam YearMonth month) {
        return transactionService.getMonthlySummary(month);
    }
}
