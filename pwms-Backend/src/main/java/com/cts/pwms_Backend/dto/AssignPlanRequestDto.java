package com.cts.pwms_Backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AssignPlanRequestDto(

        @NotNull(message = "Plan ID cannot be null")
        @Min(value = 1, message = "Plan ID must be a positive number")
        Integer planId,

        @NotNull(message = "Patient ID cannot be null")
        @Min(value = 1, message = "Patient ID must be a positive number")
        Integer patientId
) {
}