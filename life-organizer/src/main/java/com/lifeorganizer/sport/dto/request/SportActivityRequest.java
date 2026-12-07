package com.lifeorganizer.sport.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SportActivityRequest(
        @NotBlank @Size(max = 60) String sportName,
        @NotNull @Positive @Max(1440) Integer durationMinutes,
        @NotNull LocalDate activityDate,
        @Size(max = 255) String notes
) {
}
