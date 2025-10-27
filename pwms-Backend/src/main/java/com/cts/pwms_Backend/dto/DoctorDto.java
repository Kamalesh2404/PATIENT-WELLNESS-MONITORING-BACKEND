package com.cts.pwms_Backend.dto;


public record DoctorDto(
        int id,
        String fname,
        String lname,
        int totalExperience,
        Long mobile
) {
}
