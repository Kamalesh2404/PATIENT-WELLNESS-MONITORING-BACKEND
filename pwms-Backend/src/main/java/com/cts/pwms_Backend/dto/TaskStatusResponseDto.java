package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.enums.TaskStatus;

public record TaskStatusResponseDto(int taskId, String taskName, int dayNumber, TaskStatus status) {
}
