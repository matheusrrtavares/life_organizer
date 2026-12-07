package com.lifeorganizer.vehicle.repository;

import com.lifeorganizer.vehicle.entity.MaintenanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {

    List<MaintenanceRecord> findByVehicleIdOrderByServiceDateDesc(Long vehicleId);

    Optional<MaintenanceRecord> findByIdAndVehicleId(Long recordId, Long vehicleId);
}
