package com.lifeorganizer.vehicle.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record VehicleRequest(
        @NotBlank @Size(max = 60) String nickname,
        @NotBlank @Size(max = 100) String model,
        @Size(max = 10) String licensePlate,
        @NotNull @PositiveOrZero Integer currentMileageKm
) {
}
