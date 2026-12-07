package com.lifeorganizer.sport.dto.response;

import com.lifeorganizer.sport.entity.SportActivity;

import java.time.LocalDate;

public record SportActivityResponse(
        Long id,
        String sportName,
        int durationMinutes,
        LocalDate activityDate,
        String notes
) {
    public static SportActivityResponse fromEntity(SportActivity activity) {
        return new SportActivityResponse(activity.getId(), activity.getSportName(), activity.getDurationMinutes(),
                activity.getActivityDate(), activity.getNotes());
    }
}
