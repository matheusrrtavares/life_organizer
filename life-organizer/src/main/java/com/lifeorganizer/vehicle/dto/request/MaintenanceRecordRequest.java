package com.lifeorganizer.vehicle.dto.request;

import com.lifeorganizer.vehicle.enums.MaintenanceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRecordRequest(
        @NotNull MaintenanceType type,
        @NotNull LocalDate serviceDate,
        @NotNull @PositiveOrZero Integer mileageKm,
        @PositiveOrZero BigDecimal cost,
        @Size(max = 255) String notes,
        @Positive Integer nextServiceMileageKm,
        LocalDate nextServiceDate
) {
}
