package com.cts.pwms_Backend.dto;

public record ChangePasswordRequestDto(
            Long mobile,
            Boolean isDoctor,
            String newPassword) {
}
