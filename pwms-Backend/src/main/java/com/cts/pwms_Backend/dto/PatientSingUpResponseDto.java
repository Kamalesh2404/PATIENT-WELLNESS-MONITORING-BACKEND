package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record PatientSingUpResponseDto(String fname,String lname, int age, Long mobile,String medicalHistory) {
}
