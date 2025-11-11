package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequestDto(

        @NotNull(message = "Task status cannot be null")
        TaskStatus taskStatus
) {
}