package com.lifeorganizer.vehicle.dto.response;

import com.lifeorganizer.vehicle.enums.MaintenanceStatus;
import com.lifeorganizer.vehicle.enums.MaintenanceType;

import java.time.LocalDate;

/**
 * Next scheduled service of a given type. Remaining values are negative when overdue
 * and null when the last record did not define that limit.
 */
public record DueMaintenanceResponse(
        MaintenanceType type,
        LocalDate lastServiceDate,
        Integer nextServiceMileageKm,
        LocalDate nextServiceDate,
        Integer remainingKm,
        Long remainingDays,
        MaintenanceStatus status
) {
}
