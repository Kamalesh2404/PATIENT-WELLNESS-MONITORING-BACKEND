package com.cts.pwms_Backend.dto;
public record WellnessPlanDto(
        int id,
        String planName,
        int days,
        String[][] tasks
) {
}
