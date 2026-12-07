package com.lifeorganizer.vehicle.service;

import com.lifeorganizer.exception.ResourceNotFoundException;
import com.lifeorganizer.vehicle.dto.request.MaintenanceRecordRequest;
import com.lifeorganizer.vehicle.dto.response.DueMaintenanceResponse;
import com.lifeorganizer.vehicle.dto.response.MaintenanceRecordResponse;
import com.lifeorganizer.vehicle.entity.MaintenanceRecord;
import com.lifeorganizer.vehicle.entity.Vehicle;
import com.lifeorganizer.vehicle.enums.MaintenanceStatus;
import com.lifeorganizer.vehicle.enums.MaintenanceType;
import com.lifeorganizer.vehicle.repository.MaintenanceRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MaintenanceService {

    static final int UPCOMING_THRESHOLD_KM = 1_000;
    static final int UPCOMING_THRESHOLD_DAYS = 30;

    private static final String RESOURCE_NAME = "Maintenance record";

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final VehicleService vehicleService;
    private final Clock clock;

    public MaintenanceService(MaintenanceRecordRepository maintenanceRecordRepository,
                              VehicleService vehicleService,
                              Clock clock) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.vehicleService = vehicleService;
        this.clock = clock;
    }

    @Transactional
    public MaintenanceRecordResponse registerMaintenance(Long vehicleId, MaintenanceRecordRequest request) {
        Vehicle vehicle = vehicleService.getExistingVehicle(vehicleId);
        vehicle.advanceMileageTo(request.mileageKm());

        MaintenanceRecord maintenanceRecord = new MaintenanceRecord(vehicle, request.type(), request.serviceDate(),
                request.mileageKm(), request.cost(), request.notes(),
                request.nextServiceMileageKm(), request.nextServiceDate());
        return MaintenanceRecordResponse.fromEntity(maintenanceRecordRepository.save(maintenanceRecord));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRecordResponse> findHistory(Long vehicleId) {
        vehicleService.getExistingVehicle(vehicleId);
        return maintenanceRecordRepository.findByVehicleIdOrderByServiceDateDesc(vehicleId).stream()
                .map(MaintenanceRecordResponse::fromEntity)
                .toList();
    }

    @Transactional
    public void deleteRecord(Long vehicleId, Long recordId) {
        MaintenanceRecord maintenanceRecord = maintenanceRecordRepository.findByIdAndVehicleId(recordId, vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, recordId));
        maintenanceRecordRepository.delete(maintenanceRecord);
    }

    /**
     * For each maintenance type, looks at the most recent record and reports it
     * when the next service is overdue or within the upcoming thresholds.
     */
    @Transactional(readOnly = true)
    public List<DueMaintenanceResponse> findDueMaintenance(Long vehicleId) {
        Vehicle vehicle = vehicleService.getExistingVehicle(vehicleId);
        LocalDate today = LocalDate.now(clock);

        return findLatestRecordPerType(vehicleId).values().stream()
                .filter(this::hasNextServiceScheduled)
                .map(latestRecord -> evaluateDueMaintenance(latestRecord, vehicle.getCurrentMileageKm(), today))
                .filter(dueMaintenance -> dueMaintenance.status() != MaintenanceStatus.OK)
                .sorted(Comparator.comparing(DueMaintenanceResponse::status))
                .toList();
    }

    private Map<MaintenanceType, MaintenanceRecord> findLatestRecordPerType(Long vehicleId) {
        Map<MaintenanceType, MaintenanceRecord> latestRecordPerType = new LinkedHashMap<>();
        for (MaintenanceRecord maintenanceRecord : maintenanceRecordRepository.findByVehicleIdOrderByServiceDateDesc(vehicleId)) {
            latestRecordPerType.putIfAbsent(maintenanceRecord.getType(), maintenanceRecord);
        }
        return latestRecordPerType;
    }

    private boolean hasNextServiceScheduled(MaintenanceRecord maintenanceRecord) {
        return maintenanceRecord.getNextServiceMileageKm() != null || maintenanceRecord.getNextServiceDate() != null;
    }

    private DueMaintenanceResponse evaluateDueMaintenance(MaintenanceRecord latestRecord, int currentMileageKm,
                                                          LocalDate today) {
        Integer remainingKm = latestRecord.getNextServiceMileageKm() == null
                ? null
                : latestRecord.getNextServiceMileageKm() - currentMileageKm;
        Long remainingDays = latestRecord.getNextServiceDate() == null
                ? null
                : ChronoUnit.DAYS.between(today, latestRecord.getNextServiceDate());

        return new DueMaintenanceResponse(
                latestRecord.getType(),
                latestRecord.getServiceDate(),
                latestRecord.getNextServiceMileageKm(),
                latestRecord.getNextServiceDate(),
                remainingKm,
                remainingDays,
                resolveStatus(remainingKm, remainingDays));
    }

    private MaintenanceStatus resolveStatus(Integer remainingKm, Long remainingDays) {
        boolean isOverdueByMileage = remainingKm != null && remainingKm <= 0;
        boolean isOverdueByDate = remainingDays != null && remainingDays < 0;
        if (isOverdueByMileage || isOverdueByDate) {
            return MaintenanceStatus.OVERDUE;
        }

        boolean isUpcomingByMileage = remainingKm != null && remainingKm <= UPCOMING_THRESHOLD_KM;
        boolean isUpcomingByDate = remainingDays != null && remainingDays <= UPCOMING_THRESHOLD_DAYS;
        if (isUpcomingByMileage || isUpcomingByDate) {
            return MaintenanceStatus.UPCOMING;
        }
        return MaintenanceStatus.OK;
    }
}
