package com.lifeorganizer.sport.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SportActivityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRegisterActivitiesAndBuildYearlyConsistency() throws Exception {
        registerActivity("""
                {"sportName":"Corrida","durationMinutes":45,"activityDate":"2025-03-01"}""");
        registerActivity("""
                {"sportName":"Futebol","durationMinutes":90,"activityDate":"2025-03-02"}""");

        mockMvc.perform(get("/api/sports/consistency").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days.length()").value(365))
                .andExpect(jsonPath("$.totalActiveDays").value(2))
                .andExpect(jsonPath("$.longestStreakDays").value(2))
                .andExpect(jsonPath("$.days[59].date").value("2025-03-01"))
                .andExpect(jsonPath("$.days[59].intensityLevel").value(2))
                .andExpect(jsonPath("$.days[60].intensityLevel").value(4));
    }

    @Test
    void shouldReturnBadRequestWhenSportNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/sports/activities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sportName":" ","durationMinutes":30,"activityDate":"2026-12-06"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.sportName").exists());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingUnknownActivity() throws Exception {
        mockMvc.perform(delete("/api/sports/activities/999"))
                .andExpect(status().isNotFound());
    }

    private void registerActivity(String requestBody) throws Exception {
        mockMvc.perform(post("/api/sports/activities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());
    }
}
