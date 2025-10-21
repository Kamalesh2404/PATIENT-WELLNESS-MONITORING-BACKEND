package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record PatientSignUpResponseDto(int patientId, String fname, String lname, int age, Long mobile, String medicalHistory) {
}
