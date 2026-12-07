package com.lifeorganizer.hydration.dto.response;

import java.time.LocalDate;
import java.util.List;

public record DailyHydrationResponse(
        LocalDate date,
        int totalMl,
        int dailyGoalMl,
        int goalPercentage,
        boolean goalReached,
        List<WaterIntakeResponse> intakes
) {
}
