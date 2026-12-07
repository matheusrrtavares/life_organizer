package com.lifeorganizer.hydration.dto.response;

import com.lifeorganizer.hydration.entity.WaterIntake;

import java.time.LocalDateTime;

public record WaterIntakeResponse(
        Long id,
        int amountMl,
        LocalDateTime consumedAt
) {
    public static WaterIntakeResponse fromEntity(WaterIntake waterIntake) {
        return new WaterIntakeResponse(waterIntake.getId(), waterIntake.getAmountMl(), waterIntake.getConsumedAt());
    }
}
