package com.lifeorganizer.hydration.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record HydrationGoalRequest(
        @NotNull @Positive @Max(10000) Integer dailyGoalMl
) {
}
