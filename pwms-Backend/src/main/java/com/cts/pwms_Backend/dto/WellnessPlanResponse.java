package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record WellnessPlanResponse(
        int id,
        String name,
        int days
) {
}
