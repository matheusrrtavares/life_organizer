package com.lifeorganizer.sport.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "sport_activity")
public class SportActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sport_name", nullable = false)
    private String sportName;

    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    private String notes;

    protected SportActivity() {
    }

    public SportActivity(String sportName, int durationMinutes, LocalDate activityDate, String notes) {
        this.sportName = sportName;
        this.durationMinutes = durationMinutes;
        this.activityDate = activityDate;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public String getSportName() { return sportName; }
    public int getDurationMinutes() { return durationMinutes; }
    public LocalDate getActivityDate() { return activityDate; }
    public String getNotes() { return notes; }
}
