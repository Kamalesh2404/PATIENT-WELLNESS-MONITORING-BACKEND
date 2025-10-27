package com.cts.pwms_Backend.dto;

import lombok.Builder;

import java.time.LocalDateTime;


public record ErrorResponse(String message, int status, LocalDateTime localDateTime) {

public record ErrorResponse(
        String message,
        int status,
        LocalDateTime localDateTime) {


}
