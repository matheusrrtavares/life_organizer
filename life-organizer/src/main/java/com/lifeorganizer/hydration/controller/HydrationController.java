package com.lifeorganizer.hydration.controller;

import com.lifeorganizer.hydration.dto.request.HydrationGoalRequest;
import com.lifeorganizer.hydration.dto.request.WaterIntakeRequest;
import com.lifeorganizer.hydration.dto.response.DailyHydrationResponse;
import com.lifeorganizer.hydration.dto.response.HydrationGoalResponse;
import com.lifeorganizer.hydration.dto.response.WaterIntakeResponse;
import com.lifeorganizer.hydration.service.HydrationService;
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

import java.time.LocalDate;

@RestController
@RequestMapping("/api/hydration")
public class HydrationController {

    private final HydrationService hydrationService;

    public HydrationController(HydrationService hydrationService) {
        this.hydrationService = hydrationService;
    }

    @PostMapping("/intakes")
    @ResponseStatus(HttpStatus.CREATED)
    public WaterIntakeResponse registerIntake(@Valid @RequestBody WaterIntakeRequest request) {
        return hydrationService.registerIntake(request);
    }

    @DeleteMapping("/intakes/{intakeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIntake(@PathVariable Long intakeId) {
        hydrationService.deleteIntake(intakeId);
    }

    @GetMapping("/daily")
    public DailyHydrationResponse getDailyHydration(@RequestParam(required = false) LocalDate date) {
        return hydrationService.getDailyHydration(date);
    }

    @GetMapping("/goal")
    public HydrationGoalResponse getDailyGoal() {
        return hydrationService.getDailyGoal();
    }

    @PutMapping("/goal")
    public HydrationGoalResponse changeDailyGoal(@Valid @RequestBody HydrationGoalRequest request) {
        return hydrationService.changeDailyGoal(request.dailyGoalMl());
    }
}
