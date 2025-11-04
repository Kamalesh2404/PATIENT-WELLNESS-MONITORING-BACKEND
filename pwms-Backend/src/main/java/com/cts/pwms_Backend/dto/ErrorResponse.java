package com.cts.pwms_Backend.dto;

import lombok.Builder;

import java.time.LocalDateTime;


@Builder
public record ErrorResponse(
        String message,
        int status,
        LocalDateTime localDateTime) {

}


