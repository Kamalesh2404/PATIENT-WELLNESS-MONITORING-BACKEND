package com.cts.pwms_Backend.dto;

public record PatientSingUpRequestDto(String fname,String lname, int age, Long mobile,String password,String medicalHistory) {
}
