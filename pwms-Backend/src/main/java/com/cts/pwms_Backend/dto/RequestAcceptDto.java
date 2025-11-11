package com.cts.pwms_Backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RequestAcceptDto(

        @NotNull(message = "Request ID cannot be null")
        @Min(value = 1, message = "Request ID must be a positive number")
        Integer requestId,

        @NotNull(message = "Doctor ID cannot be null")
        @Min(value = 1, message = "Doctor ID must be a positive number")
        Integer doctorId
) {
}