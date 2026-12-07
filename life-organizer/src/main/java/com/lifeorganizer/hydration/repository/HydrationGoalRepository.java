package com.lifeorganizer.hydration.repository;

import com.lifeorganizer.hydration.entity.HydrationGoal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HydrationGoalRepository extends JpaRepository<HydrationGoal, Long> {
}
