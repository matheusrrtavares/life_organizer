package com.lifeorganizer.vehicle.service;

import com.lifeorganizer.exception.ResourceNotFoundException;
import com.lifeorganizer.vehicle.dto.request.VehicleRequest;
import com.lifeorganizer.vehicle.dto.response.VehicleResponse;
import com.lifeorganizer.vehicle.entity.Vehicle;
import com.lifeorganizer.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleService {

    private static final String RESOURCE_NAME = "Vehicle";

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        Vehicle vehicle = new Vehicle(
                request.nickname(), request.model(), request.licensePlate(), request.currentMileageKm());
        return VehicleResponse.fromEntity(vehicleRepository.save(vehicle));
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll() {
        return vehicleRepository.findAll().stream().map(VehicleResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponse findById(Long vehicleId) {
        return VehicleResponse.fromEntity(getExistingVehicle(vehicleId));
    }

    @Transactional
    public VehicleResponse update(Long vehicleId, VehicleRequest request) {
        Vehicle vehicle = getExistingVehicle(vehicleId);
        vehicle.updateDetails(request.nickname(), request.model(), request.licensePlate(), request.currentMileageKm());
        return VehicleResponse.fromEntity(vehicle);
    }

    @Transactional
    public void delete(Long vehicleId) {
        vehicleRepository.delete(getExistingVehicle(vehicleId));
    }

    Vehicle getExistingVehicle(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, vehicleId));
    }
}
