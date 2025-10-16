package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record DoctorLoginRequestDto(Long mobile, String password) {
//    compact constructor-->it allows to add custom validations
    public DoctorLoginRequestDto {

        if(mobile == null || mobile.toString().length() != 10) {
            throw new IllegalArgumentException("Mobile number must be a 10-digit number.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank.");
        }

        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }



    }


}
