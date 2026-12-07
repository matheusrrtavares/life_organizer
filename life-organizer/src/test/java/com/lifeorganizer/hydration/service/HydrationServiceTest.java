package com.lifeorganizer.hydration.service;

import com.lifeorganizer.hydration.dto.response.DailyHydrationResponse;
import com.lifeorganizer.hydration.entity.HydrationGoal;
import com.lifeorganizer.hydration.entity.WaterIntake;
import com.lifeorganizer.hydration.repository.HydrationGoalRepository;
import com.lifeorganizer.hydration.repository.WaterIntakeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HydrationServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 6);

    @Mock
    private WaterIntakeRepository waterIntakeRepository;

    @Mock
    private HydrationGoalRepository hydrationGoalRepository;

    private HydrationService hydrationService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(TODAY.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        hydrationService = new HydrationService(waterIntakeRepository, hydrationGoalRepository, fixedClock);
        when(hydrationGoalRepository.findById(HydrationGoal.DEFAULT_GOAL_ID))
                .thenReturn(Optional.of(new HydrationGoal(HydrationGoal.DEFAULT_GOAL_ID, 2000)));
    }

    @Test
    void shouldComputeTotalAndPercentageOfGoalForTheDay() {
        givenIntakesOfToday(new WaterIntake(500, TODAY.atTime(8, 0)), new WaterIntake(750, TODAY.atTime(14, 0)));

        DailyHydrationResponse dailyHydration = hydrationService.getDailyHydration(TODAY);

        assertThat(dailyHydration.totalMl()).isEqualTo(1250);
        assertThat(dailyHydration.goalPercentage()).isEqualTo(62);
        assertThat(dailyHydration.goalReached()).isFalse();
    }

    @Test
    void shouldMarkGoalAsReachedWhenTotalMeetsTheGoal() {
        givenIntakesOfToday(new WaterIntake(2000, TODAY.atTime(8, 0)), new WaterIntake(300, TODAY.atTime(20, 0)));

        DailyHydrationResponse dailyHydration = hydrationService.getDailyHydration(null);

        assertThat(dailyHydration.date()).isEqualTo(TODAY);
        assertThat(dailyHydration.goalPercentage()).isEqualTo(115);
        assertThat(dailyHydration.goalReached()).isTrue();
    }

    private void givenIntakesOfToday(WaterIntake... intakes) {
        when(waterIntakeRepository.findByConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAt(
                TODAY.atStartOfDay(), TODAY.plusDays(1).atStartOfDay())).thenReturn(List.of(intakes));
    }
}
