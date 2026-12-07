package com.lifeorganizer.vehicle.controller;

import com.lifeorganizer.vehicle.dto.request.MaintenanceRecordRequest;
import com.lifeorganizer.vehicle.dto.request.VehicleRequest;
import com.lifeorganizer.vehicle.dto.response.DueMaintenanceResponse;
import com.lifeorganizer.vehicle.dto.response.MaintenanceRecordResponse;
import com.lifeorganizer.vehicle.dto.response.VehicleResponse;
import com.lifeorganizer.vehicle.service.MaintenanceService;
import com.lifeorganizer.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final MaintenanceService maintenanceService;

    public VehicleController(VehicleService vehicleService, MaintenanceService maintenanceService) {
        this.vehicleService = vehicleService;
        this.maintenanceService = maintenanceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) {
        return vehicleService.create(request);
    }

    @GetMapping
    public List<VehicleResponse> findAll() {
        return vehicleService.findAll();
    }

    @GetMapping("/{vehicleId}")
    public VehicleResponse findById(@PathVariable Long vehicleId) {
        return vehicleService.findById(vehicleId);
    }

    @PutMapping("/{vehicleId}")
    public VehicleResponse update(@PathVariable Long vehicleId, @Valid @RequestBody VehicleRequest request) {
        return vehicleService.update(vehicleId, request);
    }

    @DeleteMapping("/{vehicleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long vehicleId) {
        vehicleService.delete(vehicleId);
    }

    @PostMapping("/{vehicleId}/maintenance")
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceRecordResponse registerMaintenance(@PathVariable Long vehicleId,
                                                         @Valid @RequestBody MaintenanceRecordRequest request) {
        return maintenanceService.registerMaintenance(vehicleId, request);
    }

    @GetMapping("/{vehicleId}/maintenance")
    public List<MaintenanceRecordResponse> findMaintenanceHistory(@PathVariable Long vehicleId) {
        return maintenanceService.findHistory(vehicleId);
    }

    @DeleteMapping("/{vehicleId}/maintenance/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMaintenanceRecord(@PathVariable Long vehicleId, @PathVariable Long recordId) {
        maintenanceService.deleteRecord(vehicleId, recordId);
    }

    @GetMapping("/{vehicleId}/maintenance/due")
    public List<DueMaintenanceResponse> findDueMaintenance(@PathVariable Long vehicleId) {
        return maintenanceService.findDueMaintenance(vehicleId);
    }
}
