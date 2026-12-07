package com.lifeorganizer.sport.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StreakCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 6);

    @Test
    void currentStreakShouldCountConsecutiveDaysEndingToday() {
        List<LocalDate> activeDates = List.of(TODAY, TODAY.minusDays(1), TODAY.minusDays(2), TODAY.minusDays(5));

        assertThat(StreakCalculator.calculateCurrentStreak(activeDates, TODAY)).isEqualTo(3);
    }

    @Test
    void currentStreakShouldStayAliveWhenOnlyYesterdayIsActive() {
        List<LocalDate> activeDates = List.of(TODAY.minusDays(1), TODAY.minusDays(2));

        assertThat(StreakCalculator.calculateCurrentStreak(activeDates, TODAY)).isEqualTo(2);
    }

    @Test
    void currentStreakShouldBeZeroWhenLastActivityIsOlderThanYesterday() {
        assertThat(StreakCalculator.calculateCurrentStreak(List.of(TODAY.minusDays(2)), TODAY)).isZero();
    }

    @Test
    void longestStreakShouldFindTheLongestRunIgnoringDuplicatesAndOrder() {
        List<LocalDate> activeDates = List.of(
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 2),
                LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 3), LocalDate.of(2026, 3, 11));

        assertThat(StreakCalculator.calculateLongestStreak(activeDates)).isEqualTo(3);
    }

    @Test
    void longestStreakShouldCrossYearBoundary() {
        List<LocalDate> activeDates = List.of(LocalDate.of(2025, 12, 31), LocalDate.of(2026, 1, 1));

        assertThat(StreakCalculator.calculateLongestStreak(activeDates)).isEqualTo(2);
    }

    @Test
    void streaksShouldBeZeroWithoutActivities() {
        assertThat(StreakCalculator.calculateLongestStreak(List.of())).isZero();
        assertThat(StreakCalculator.calculateCurrentStreak(List.of(), TODAY)).isZero();
    }
}
