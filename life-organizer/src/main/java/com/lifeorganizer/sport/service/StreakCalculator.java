package com.lifeorganizer.sport.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Pure streak logic, kept apart from persistence so it is simple to read and test.
 * A streak is a sequence of consecutive days with at least one activity.
 */
public final class StreakCalculator {

    private StreakCalculator() {
    }

    /**
     * Counts consecutive active days ending today. If today has no activity yet,
     * the streak is still alive when yesterday was active (the day is not over).
     */
    public static int calculateCurrentStreak(Collection<LocalDate> activeDates, LocalDate today) {
        Set<LocalDate> activeDateSet = Set.copyOf(activeDates);
        LocalDate streakDay = activeDateSet.contains(today) ? today : today.minusDays(1);

        int streakLength = 0;
        while (activeDateSet.contains(streakDay)) {
            streakLength++;
            streakDay = streakDay.minusDays(1);
        }
        return streakLength;
    }

    public static int calculateLongestStreak(Collection<LocalDate> activeDates) {
        List<LocalDate> sortedDates = List.copyOf(new TreeSet<>(activeDates));

        int longestStreak = 0;
        int runningStreak = 0;
        LocalDate previousDate = null;
        for (LocalDate activeDate : sortedDates) {
            boolean continuesStreak = previousDate != null && previousDate.plusDays(1).equals(activeDate);
            runningStreak = continuesStreak ? runningStreak + 1 : 1;
            longestStreak = Math.max(longestStreak, runningStreak);
            previousDate = activeDate;
        }
        return longestStreak;
    }
}
