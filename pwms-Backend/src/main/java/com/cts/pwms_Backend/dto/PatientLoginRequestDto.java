package com.cts.pwms_Backend.dto;

import lombok.Builder;

@Builder
public record PatientLoginRequestDto(Long mobile,String password) {
}
