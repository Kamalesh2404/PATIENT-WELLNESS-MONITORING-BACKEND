package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record DoctorDto(
        int doctorId,
        String fname,
        String lname,
        int totalExperience,
        Long mobile) {
}
