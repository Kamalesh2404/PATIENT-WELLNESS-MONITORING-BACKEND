package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record WellnessPlanDto(
        int id,
        String planName,
        int days,
        String[][] tasks
) {
}
