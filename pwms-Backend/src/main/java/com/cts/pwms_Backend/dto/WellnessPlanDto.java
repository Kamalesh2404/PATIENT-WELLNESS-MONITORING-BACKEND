package com.cts.pwms_Backend.dto;

import java.util.List;

public record WellnessPlanDto(
        int id,
        String planName,
        int days,
        List<TaskDto> taskDtoList
) {
}
