package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record PatientLoginResponseDto(Long mobile,int patientId,String fname,String lname,int age,String medicalHistory,String token) {
}
