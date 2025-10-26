package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record DoctorSignUpRequestDto(

        String fname,
        String lname,
        int totalExperience,
        Long mobile,
        String password) {
}
