package com.cts.pwms_Backend.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record NotificationDto(
        int id,
        int userId,
        String description,
        boolean isSeen,
        LocalDateTime timeStamp
) {
}
