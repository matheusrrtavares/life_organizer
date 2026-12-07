package com.lifeorganizer.vehicle.entity;

import com.lifeorganizer.vehicle.enums.MaintenanceType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "maintenance_record")
public class MaintenanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MaintenanceType type;

    @Column(name = "service_date", nullable = false)
    private LocalDate serviceDate;

    @Column(name = "mileage_km", nullable = false)
    private int mileageKm;

    private BigDecimal cost;

    private String notes;

    @Column(name = "next_service_mileage_km")
    private Integer nextServiceMileageKm;

    @Column(name = "next_service_date")
    private LocalDate nextServiceDate;

    protected MaintenanceRecord() {
    }

    public MaintenanceRecord(Vehicle vehicle, MaintenanceType type, LocalDate serviceDate, int mileageKm,
                             BigDecimal cost, String notes, Integer nextServiceMileageKm, LocalDate nextServiceDate) {
        this.vehicle = vehicle;
        this.type = type;
        this.serviceDate = serviceDate;
        this.mileageKm = mileageKm;
        this.cost = cost;
        this.notes = notes;
        this.nextServiceMileageKm = nextServiceMileageKm;
        this.nextServiceDate = nextServiceDate;
    }

    public Long getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public MaintenanceType getType() { return type; }
    public LocalDate getServiceDate() { return serviceDate; }
    public int getMileageKm() { return mileageKm; }
    public BigDecimal getCost() { return cost; }
    public String getNotes() { return notes; }
    public Integer getNextServiceMileageKm() { return nextServiceMileageKm; }
    public LocalDate getNextServiceDate() { return nextServiceDate; }
}
