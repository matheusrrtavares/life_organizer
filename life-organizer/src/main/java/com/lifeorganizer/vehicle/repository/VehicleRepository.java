package com.lifeorganizer.vehicle.repository;

import com.lifeorganizer.vehicle.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
}
