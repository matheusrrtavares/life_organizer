package com.lifeorganizer.hydration.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HydrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRegisterIntakesAndReportDailyProgressAgainstChangedGoal() throws Exception {
        mockMvc.perform(put("/api/hydration/goal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dailyGoalMl":3000}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyGoalMl").value(3000));

        registerIntake("""
                {"amountMl":1000,"consumedAt":"2026-12-06T09:00:00"}""");
        registerIntake("""
                {"amountMl":500,"consumedAt":"2026-12-06T15:30:00"}""");
        registerIntake("""
                {"amountMl":800,"consumedAt":"2026-12-05T22:00:00"}""");

        mockMvc.perform(get("/api/hydration/daily").param("date", "2026-12-06"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMl").value(1500))
                .andExpect(jsonPath("$.goalPercentage").value(50))
                .andExpect(jsonPath("$.intakes.length()").value(2));
    }

    @Test
    void shouldReturnBadRequestWhenAmountIsNotPositive() throws Exception {
        mockMvc.perform(post("/api/hydration/intakes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amountMl":0}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.amountMl").exists());
    }

    private void registerIntake(String requestBody) throws Exception {
        mockMvc.perform(post("/api/hydration/intakes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());
    }
}
