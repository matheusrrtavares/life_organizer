package com.lifeorganizer.vehicle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehicle")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nickname;

    @Column(nullable = false)
    private String model;

    @Column(name = "license_plate")
    private String licensePlate;

    @Column(name = "current_mileage_km", nullable = false)
    private int currentMileageKm;

    protected Vehicle() {
    }

    public Vehicle(String nickname, String model, String licensePlate, int currentMileageKm) {
        updateDetails(nickname, model, licensePlate, currentMileageKm);
    }

    public void updateDetails(String nickname, String model, String licensePlate, int currentMileageKm) {
        this.nickname = nickname;
        this.model = model;
        this.licensePlate = licensePlate;
        this.currentMileageKm = currentMileageKm;
    }

    /** Odometer only moves forward: a lower reading is ignored. */
    public void advanceMileageTo(int mileageKm) {
        if (mileageKm > currentMileageKm) {
            this.currentMileageKm = mileageKm;
        }
    }

    public Long getId() { return id; }
    public String getNickname() { return nickname; }
    public String getModel() { return model; }
    public String getLicensePlate() { return licensePlate; }
    public int getCurrentMileageKm() { return currentMileageKm; }
}
