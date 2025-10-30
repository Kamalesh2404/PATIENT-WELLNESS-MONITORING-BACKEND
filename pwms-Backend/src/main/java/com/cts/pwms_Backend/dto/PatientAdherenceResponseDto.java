package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record PatientAdherenceResponseDto(
        float adherencePercent,
        long numberOfDaysCompleted,
        int totalNumberOfDays,
        String[][] trackerArray,
        WellnessPlanDto assignedPlan
) {}
