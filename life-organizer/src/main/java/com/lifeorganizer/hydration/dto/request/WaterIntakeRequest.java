package com.lifeorganizer.hydration.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

/** consumedAt is optional: when omitted, the current time is used. */
public record WaterIntakeRequest(
        @NotNull @Positive @Max(5000) Integer amountMl,
        LocalDateTime consumedAt
) {
}
