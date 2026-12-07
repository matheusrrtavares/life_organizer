package com.lifeorganizer.sport.dto.response;

import java.time.LocalDate;

/** One square of the GitHub-style heatmap. intensityLevel goes from 0 (no activity) to 4. */
public record DailyActivityResponse(
        LocalDate date,
        int activityCount,
        int totalMinutes,
        int intensityLevel
) {
}
