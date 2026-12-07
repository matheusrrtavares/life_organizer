package com.lifeorganizer.vehicle.dto.response;

import com.lifeorganizer.vehicle.entity.MaintenanceRecord;
import com.lifeorganizer.vehicle.enums.MaintenanceType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRecordResponse(
        Long id,
        Long vehicleId,
        MaintenanceType type,
        LocalDate serviceDate,
        int mileageKm,
        BigDecimal cost,
        String notes,
        Integer nextServiceMileageKm,
        LocalDate nextServiceDate
) {
    public static MaintenanceRecordResponse fromEntity(MaintenanceRecord maintenanceRecord) {
        return new MaintenanceRecordResponse(
                maintenanceRecord.getId(),
                maintenanceRecord.getVehicle().getId(),
                maintenanceRecord.getType(),
                maintenanceRecord.getServiceDate(),
                maintenanceRecord.getMileageKm(),
                maintenanceRecord.getCost(),
                maintenanceRecord.getNotes(),
                maintenanceRecord.getNextServiceMileageKm(),
                maintenanceRecord.getNextServiceDate()
        );
    }
}
