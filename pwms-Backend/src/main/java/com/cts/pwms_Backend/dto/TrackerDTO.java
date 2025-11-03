package com.cts.pwms_Backend.dto;
import com.cts.pwms_Backend.enums.TaskStatus;
public record TrackerDTO(
        int id,
        String taskName,
        int taskNumber,
        TaskStatus taskStatus

) {
}
