package com.lifeorganizer.vehicle.controller;

import com.jayway.jsonpath.JsonPath;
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
class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registeringMaintenanceShouldAdvanceVehicleMileageAndAppearInDueList() throws Exception {
        long vehicleId = createVehicle();

        mockMvc.perform(post("/api/vehicles/{vehicleId}/maintenance", vehicleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"OIL_CHANGE","serviceDate":"2026-12-01","mileageKm":30500,
                                 "cost":180.00,"nextServiceMileageKm":31000}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/vehicles/{vehicleId}", vehicleId))
                .andExpect(jsonPath("$.currentMileageKm").value(30500));

        mockMvc.perform(get("/api/vehicles/{vehicleId}/maintenance/due", vehicleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("OIL_CHANGE"))
                .andExpect(jsonPath("$[0].status").value("UPCOMING"))
                .andExpect(jsonPath("$[0].remainingKm").value(500));
    }

    @Test
    void shouldReturnBadRequestWhenNicknameIsBlank() throws Exception {
        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname":"","model":"Onix","currentMileageKm":1000}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nickname").exists());
    }

    @Test
    void shouldReturnNotFoundForMaintenanceOfUnknownVehicle() throws Exception {
        mockMvc.perform(get("/api/vehicles/999/maintenance"))
                .andExpect(status().isNotFound());
    }

    private long createVehicle() throws Exception {
        String responseBody = mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nickname":"Carro","model":"Onix 1.0","licensePlate":"ABC1D23","currentMileageKm":30000}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(responseBody, "$.id")).longValue();
    }
}
