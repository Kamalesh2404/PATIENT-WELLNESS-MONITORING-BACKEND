package com.cts.pwms_Backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DoctorEditProfileRequestDto(
        @NotNull(message = "Mobile number cannot be null")
        @Min(value = 1000000000L, message = "Mobile number must be at least 10 digits")
        Long mobile
) {
}
