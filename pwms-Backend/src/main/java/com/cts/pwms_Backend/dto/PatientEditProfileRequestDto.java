
package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record PatientEditProfileRequestDto(
        int id,
        String medicalHistory) {
}
