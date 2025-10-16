package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record DoctorSingUpResponseDto(String fname, String lname, int totalExperience, Long mobile) {
}
