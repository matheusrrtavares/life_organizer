package com.lifeorganizer.sport.service;

import com.lifeorganizer.sport.dto.response.ConsistencyResponse;
import com.lifeorganizer.sport.dto.response.DailyActivityResponse;
import com.lifeorganizer.sport.entity.SportActivity;
import com.lifeorganizer.sport.repository.SportActivityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SportActivityServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 6);

    @Mock
    private SportActivityRepository sportActivityRepository;

    private SportActivityService sportActivityService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(TODAY.atTime(10, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        sportActivityService = new SportActivityService(sportActivityRepository, fixedClock);
    }

    @Test
    void consistencyShouldHaveOneEntryPerDayAndAggregateActivitiesOfSameDay() {
        List<SportActivity> activitiesOf2026 = List.of(
                new SportActivity("Corrida", 40, TODAY, null),
                new SportActivity("Musculação", 30, TODAY, null),
                new SportActivity("Natação", 20, TODAY.minusDays(1), null));
        when(sportActivityRepository.findByActivityDateBetweenOrderByActivityDateDesc(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31))).thenReturn(activitiesOf2026);
        when(sportActivityRepository.findAllDistinctActivityDates()).thenReturn(List.of(TODAY, TODAY.minusDays(1)));

        ConsistencyResponse consistency = sportActivityService.getConsistency(2026);

        assertThat(consistency.days()).hasSize(365);
        assertThat(consistency.totalActiveDays()).isEqualTo(2);
        assertThat(consistency.currentStreakDays()).isEqualTo(2);
        DailyActivityResponse today = findDay(consistency, TODAY);
        assertThat(today.activityCount()).isEqualTo(2);
        assertThat(today.totalMinutes()).isEqualTo(70);
        assertThat(today.intensityLevel()).isEqualTo(3);
        assertThat(findDay(consistency, TODAY.minusDays(2)).intensityLevel()).isZero();
    }

    @Test
    void intensityLevelShouldFollowMinuteThresholds() {
        assertThat(SportActivityService.calculateIntensityLevel(0)).isZero();
        assertThat(SportActivityService.calculateIntensityLevel(29)).isEqualTo(1);
        assertThat(SportActivityService.calculateIntensityLevel(30)).isEqualTo(2);
        assertThat(SportActivityService.calculateIntensityLevel(60)).isEqualTo(3);
        assertThat(SportActivityService.calculateIntensityLevel(90)).isEqualTo(4);
    }

    private DailyActivityResponse findDay(ConsistencyResponse consistency, LocalDate date) {
        return consistency.days().stream().filter(day -> day.date().equals(date)).findFirst().orElseThrow();
    }
}
