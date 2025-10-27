package com.cts.pwms_Backend.dto;

import java.time.LocalDateTime;

public record ErrorResponse(
        String message,
        int status,
        LocalDateTime localDateTime) {

}
