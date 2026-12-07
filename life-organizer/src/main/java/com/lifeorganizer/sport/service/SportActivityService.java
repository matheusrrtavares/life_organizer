package com.lifeorganizer.sport.service;

import com.lifeorganizer.exception.ResourceNotFoundException;
import com.lifeorganizer.sport.dto.request.SportActivityRequest;
import com.lifeorganizer.sport.dto.response.ConsistencyResponse;
import com.lifeorganizer.sport.dto.response.DailyActivityResponse;
import com.lifeorganizer.sport.dto.response.SportActivityResponse;
import com.lifeorganizer.sport.entity.SportActivity;
import com.lifeorganizer.sport.repository.SportActivityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SportActivityService {

    private static final String RESOURCE_NAME = "Sport activity";

    private final SportActivityRepository sportActivityRepository;
    private final Clock clock;

    public SportActivityService(SportActivityRepository sportActivityRepository, Clock clock) {
        this.sportActivityRepository = sportActivityRepository;
        this.clock = clock;
    }

    @Transactional
    public SportActivityResponse registerActivity(SportActivityRequest request) {
        SportActivity activity = new SportActivity(
                request.sportName(), request.durationMinutes(), request.activityDate(), request.notes());
        return SportActivityResponse.fromEntity(sportActivityRepository.save(activity));
    }

    @Transactional(readOnly = true)
    public List<SportActivityResponse> findActivities(LocalDate startDate, LocalDate endDate) {
        List<SportActivity> activities = (startDate == null || endDate == null)
                ? sportActivityRepository.findAllByOrderByActivityDateDesc()
                : sportActivityRepository.findByActivityDateBetweenOrderByActivityDateDesc(startDate, endDate);
        return activities.stream().map(SportActivityResponse::fromEntity).toList();
    }

    @Transactional
    public void deleteActivity(Long activityId) {
        SportActivity activity = sportActivityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, activityId));
        sportActivityRepository.delete(activity);
    }

    /**
     * Builds one entry per day of the year (heatmap squares) plus streaks.
     * Streaks consider the whole history, so a streak that started last year still counts.
     */
    @Transactional(readOnly = true)
    public ConsistencyResponse getConsistency(int year) {
        Year targetYear = Year.of(year);
        LocalDate firstDayOfYear = targetYear.atDay(1);
        LocalDate lastDayOfYear = targetYear.atDay(targetYear.length());

        Map<LocalDate, List<SportActivity>> activitiesByDate = sportActivityRepository
                .findByActivityDateBetweenOrderByActivityDateDesc(firstDayOfYear, lastDayOfYear).stream()
                .collect(Collectors.groupingBy(SportActivity::getActivityDate));

        List<DailyActivityResponse> days = new ArrayList<>();
        for (LocalDate day = firstDayOfYear; !day.isAfter(lastDayOfYear); day = day.plusDays(1)) {
            days.add(buildDailyActivity(day, activitiesByDate.getOrDefault(day, List.of())));
        }

        List<LocalDate> allActiveDates = sportActivityRepository.findAllDistinctActivityDates();
        return new ConsistencyResponse(
                year,
                activitiesByDate.size(),
                StreakCalculator.calculateCurrentStreak(allActiveDates, LocalDate.now(clock)),
                StreakCalculator.calculateLongestStreak(allActiveDates),
                days);
    }

    private DailyActivityResponse buildDailyActivity(LocalDate day, List<SportActivity> activitiesOfDay) {
        int totalMinutes = activitiesOfDay.stream().mapToInt(SportActivity::getDurationMinutes).sum();
        return new DailyActivityResponse(day, activitiesOfDay.size(), totalMinutes, calculateIntensityLevel(totalMinutes));
    }

    /**
     * Fixed thresholds by total minutes of the day:
     * 0 = none, 1 = under 30 min, 2 = 30-59, 3 = 60-89, 4 = 90+.
     */
    static int calculateIntensityLevel(int totalMinutes) {
        if (totalMinutes <= 0) return 0;
        if (totalMinutes < 30) return 1;
        if (totalMinutes < 60) return 2;
        if (totalMinutes < 90) return 3;
        return 4;
    }
}
