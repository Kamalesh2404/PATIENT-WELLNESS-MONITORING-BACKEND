package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.enums.Category;
import lombok.Builder;

@Builder
public record DoctorLoginResponseDto(Long mobile,int doctorId,String fname, String lname, int totalExperience, Category department,String token) {
}
