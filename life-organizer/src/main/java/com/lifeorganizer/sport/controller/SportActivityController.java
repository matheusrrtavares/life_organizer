package com.lifeorganizer.sport.controller;

import com.lifeorganizer.sport.dto.request.SportActivityRequest;
import com.lifeorganizer.sport.dto.response.ConsistencyResponse;
import com.lifeorganizer.sport.dto.response.SportActivityResponse;
import com.lifeorganizer.sport.service.SportActivityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sports")
public class SportActivityController {

    private final SportActivityService sportActivityService;

    public SportActivityController(SportActivityService sportActivityService) {
        this.sportActivityService = sportActivityService;
    }

    @PostMapping("/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public SportActivityResponse registerActivity(@Valid @RequestBody SportActivityRequest request) {
        return sportActivityService.registerActivity(request);
    }

    @GetMapping("/activities")
    public List<SportActivityResponse> findActivities(@RequestParam(required = false) LocalDate startDate,
                                                      @RequestParam(required = false) LocalDate endDate) {
        return sportActivityService.findActivities(startDate, endDate);
    }

    @DeleteMapping("/activities/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActivity(@PathVariable Long activityId) {
        sportActivityService.deleteActivity(activityId);
    }

    @GetMapping("/consistency")
    public ConsistencyResponse getConsistency(@RequestParam int year) {
        return sportActivityService.getConsistency(year);
    }
}
