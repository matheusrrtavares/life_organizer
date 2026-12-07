package com.lifeorganizer.hydration.repository;

import com.lifeorganizer.hydration.entity.WaterIntake;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface WaterIntakeRepository extends JpaRepository<WaterIntake, Long> {

    List<WaterIntake> findByConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAt(
            LocalDateTime startInclusive, LocalDateTime endExclusive);
}
