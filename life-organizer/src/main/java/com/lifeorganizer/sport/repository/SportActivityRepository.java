package com.lifeorganizer.sport.repository;

import com.lifeorganizer.sport.entity.SportActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface SportActivityRepository extends JpaRepository<SportActivity, Long> {

    List<SportActivity> findByActivityDateBetweenOrderByActivityDateDesc(LocalDate startDate, LocalDate endDate);

    List<SportActivity> findAllByOrderByActivityDateDesc();

    @Query("SELECT DISTINCT activity.activityDate FROM SportActivity activity")
    List<LocalDate> findAllDistinctActivityDates();
}
