package com.lifeorganizer.finance.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FinancialTransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateTransactionsAndReturnMonthlySummary() throws Exception {
        createTransaction("""
                {"type":"INCOME","category":"SALARY","amount":4000.00,"transactionDate":"2026-12-05"}""");
        createTransaction("""
                {"type":"EXPENSE","category":"FOOD","amount":250.00,"transactionDate":"2026-12-06","description":"Mercado"}""");

        mockMvc.perform(get("/api/finance/summary").param("month", "2026-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(4000.00))
                .andExpect(jsonPath("$.totalExpense").value(250.00))
                .andExpect(jsonPath("$.balance").value(3750.00));
    }

    @Test
    void shouldReturnBadRequestWhenAmountIsMissing() throws Exception {
        mockMvc.perform(post("/api/finance/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"EXPENSE","category":"FOOD","transactionDate":"2026-12-06"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.amount").exists());
    }

    @Test
    void shouldReturnNotFoundForUnknownTransaction() throws Exception {
        mockMvc.perform(get("/api/finance/transactions/999"))
                .andExpect(status().isNotFound());
    }

    private void createTransaction(String requestBody) throws Exception {
        mockMvc.perform(post("/api/finance/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());
    }
}
