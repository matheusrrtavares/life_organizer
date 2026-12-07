package com.lifeorganizer.vehicle.dto.response;

import com.lifeorganizer.vehicle.entity.Vehicle;

public record VehicleResponse(
        Long id,
        String nickname,
        String model,
        String licensePlate,
        int currentMileageKm
) {
    public static VehicleResponse fromEntity(Vehicle vehicle) {
        return new VehicleResponse(vehicle.getId(), vehicle.getNickname(), vehicle.getModel(),
                vehicle.getLicensePlate(), vehicle.getCurrentMileageKm());
    }
}
