package com.lifeorganizer.hydration.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hydration_goal")
public class HydrationGoal {

    /** Id of the only goal row while the system has a single user (seeded in V3 migration). */
    public static final Long DEFAULT_GOAL_ID = 1L;

    @Id
    private Long id;

    @Column(name = "daily_goal_ml", nullable = false)
    private int dailyGoalMl;

    protected HydrationGoal() {
    }

    public HydrationGoal(Long id, int dailyGoalMl) {
        this.id = id;
        this.dailyGoalMl = dailyGoalMl;
    }

    public void changeDailyGoal(int dailyGoalMl) {
        this.dailyGoalMl = dailyGoalMl;
    }

    public Long getId() { return id; }
    public int getDailyGoalMl() { return dailyGoalMl; }
}
