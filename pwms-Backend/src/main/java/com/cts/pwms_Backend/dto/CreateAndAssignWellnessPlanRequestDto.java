package com.cts.pwms_Backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAndAssignWellnessPlanRequestDto(

        @NotBlank(message = "Plan name cannot be empty")
        @Size(max = 100, message = "Plan name cannot be longer than 100 characters")
        String planName,

        @NotNull(message = "Number of days cannot be null")
        @Min(value = 1, message = "Plan must be for at least 1 day")
        Integer days,

        @NotNull(message = "Tasks cannot be null")
        @Size(min = 1, message = "At least one day of tasks must be provided")
        String[][] tasks,

        @NotNull(message = "Patient ID cannot be null")
        @Min(value = 1, message = "Patient ID must be a positive number")
        Integer patientId
) {
}