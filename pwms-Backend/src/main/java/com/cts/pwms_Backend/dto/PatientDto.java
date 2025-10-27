package com.cts.pwms_Backend.dto;

public record PatientDto(
        int id,
        String fname,
        String lname,
        int age,
        Long mobile,
        String medicalHistory

) {
}
