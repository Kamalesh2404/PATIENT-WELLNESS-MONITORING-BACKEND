package com.cts.pwms_Backend.dto;

public record PatientEditProfileRequestDto(
        int id,
        String medicalHistory,
        Long mobile
) {
}
