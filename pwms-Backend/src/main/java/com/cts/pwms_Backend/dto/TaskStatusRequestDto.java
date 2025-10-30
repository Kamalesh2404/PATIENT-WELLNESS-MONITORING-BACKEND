package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.enums.TaskStatus;

public record TaskStatusRequestDto(int trackerId,TaskStatus taskStatus) {
}
