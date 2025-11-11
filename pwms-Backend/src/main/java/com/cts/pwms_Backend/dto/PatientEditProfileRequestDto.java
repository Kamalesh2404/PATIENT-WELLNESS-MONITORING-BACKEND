package com.cts.pwms_Backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PatientEditProfileRequestDto(
        @NotNull(message = "Patient ID cannot be null")
        @Min(value = 1, message = "Patient ID must be a positive number")
        Integer id,

        String medicalHistory,

        @NotNull(message = "Mobile number cannot be null")
        @Min(value = 1000000000L, message = "Mobile number must be at least 10 digits")
        Long mobile
) {
}
