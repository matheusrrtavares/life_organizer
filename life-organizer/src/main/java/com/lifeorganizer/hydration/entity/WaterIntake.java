package com.lifeorganizer.hydration.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "water_intake")
public class WaterIntake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "amount_ml", nullable = false)
    private int amountMl;

    @Column(name = "consumed_at", nullable = false)
    private LocalDateTime consumedAt;

    protected WaterIntake() {
    }

    public WaterIntake(int amountMl, LocalDateTime consumedAt) {
        this.amountMl = amountMl;
        this.consumedAt = consumedAt;
    }

    public Long getId() { return id; }
    public int getAmountMl() { return amountMl; }
    public LocalDateTime getConsumedAt() { return consumedAt; }
}
