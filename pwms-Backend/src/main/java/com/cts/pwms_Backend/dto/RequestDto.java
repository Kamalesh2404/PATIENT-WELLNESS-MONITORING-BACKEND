package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.enums.Category;
import lombok.Builder;

@Builder
public record RequestDto(
        int id,
        String requestDescription,
        boolean isAccepted,
        Category category,
        int patientId
) {
}