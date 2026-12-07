package com.lifeorganizer.hydration.service;

import com.lifeorganizer.hydration.dto.request.WaterIntakeRequest;
import com.lifeorganizer.hydration.dto.response.DailyHydrationResponse;
import com.lifeorganizer.hydration.dto.response.HydrationGoalResponse;
import com.lifeorganizer.hydration.dto.response.WaterIntakeResponse;
import com.lifeorganizer.hydration.entity.HydrationGoal;
import com.lifeorganizer.hydration.entity.WaterIntake;
import com.lifeorganizer.hydration.repository.HydrationGoalRepository;
import com.lifeorganizer.hydration.repository.WaterIntakeRepository;
import com.lifeorganizer.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class HydrationService {

    private static final String RESOURCE_NAME = "Water intake";

    private final WaterIntakeRepository waterIntakeRepository;
    private final HydrationGoalRepository hydrationGoalRepository;
    private final Clock clock;

    public HydrationService(WaterIntakeRepository waterIntakeRepository,
                            HydrationGoalRepository hydrationGoalRepository,
                            Clock clock) {
        this.waterIntakeRepository = waterIntakeRepository;
        this.hydrationGoalRepository = hydrationGoalRepository;
        this.clock = clock;
    }

    @Transactional
    public WaterIntakeResponse registerIntake(WaterIntakeRequest request) {
        LocalDateTime consumedAt = request.consumedAt() != null ? request.consumedAt() : LocalDateTime.now(clock);
        WaterIntake waterIntake = new WaterIntake(request.amountMl(), consumedAt);
        return WaterIntakeResponse.fromEntity(waterIntakeRepository.save(waterIntake));
    }

    @Transactional
    public void deleteIntake(Long intakeId) {
        WaterIntake waterIntake = waterIntakeRepository.findById(intakeId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, intakeId));
        waterIntakeRepository.delete(waterIntake);
    }

    @Transactional(readOnly = true)
    public DailyHydrationResponse getDailyHydration(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now(clock);
        List<WaterIntake> intakesOfDay = waterIntakeRepository
                .findByConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAt(
                        targetDate.atStartOfDay(), targetDate.plusDays(1).atStartOfDay());

        int totalMl = intakesOfDay.stream().mapToInt(WaterIntake::getAmountMl).sum();
        int dailyGoalMl = getGoal().getDailyGoalMl();
        int goalPercentage = totalMl * 100 / dailyGoalMl;

        return new DailyHydrationResponse(
                targetDate,
                totalMl,
                dailyGoalMl,
                goalPercentage,
                totalMl >= dailyGoalMl,
                intakesOfDay.stream().map(WaterIntakeResponse::fromEntity).toList());
    }

    @Transactional(readOnly = true)
    public HydrationGoalResponse getDailyGoal() {
        return new HydrationGoalResponse(getGoal().getDailyGoalMl());
    }

    @Transactional
    public HydrationGoalResponse changeDailyGoal(int dailyGoalMl) {
        HydrationGoal goal = getGoal();
        goal.changeDailyGoal(dailyGoalMl);
        return new HydrationGoalResponse(goal.getDailyGoalMl());
    }

    private HydrationGoal getGoal() {
        return hydrationGoalRepository.findById(HydrationGoal.DEFAULT_GOAL_ID)
                .orElseThrow(() -> new IllegalStateException("Hydration goal row is missing; check V3 migration"));
    }
}
