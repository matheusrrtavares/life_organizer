package com.lifeorganizer.sport.dto.response;

import java.util.List;

public record ConsistencyResponse(
        int year,
        int totalActiveDays,
        int currentStreakDays,
        int longestStreakDays,
        List<DailyActivityResponse> days
) {
}
