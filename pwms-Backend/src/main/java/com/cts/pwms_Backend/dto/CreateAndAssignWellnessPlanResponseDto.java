package com.cts.pwms_Backend.dto;

public record CreateAndAssignWellnessPlanResponseDto(String planName, int days, String[][] tasks, int patientId) {
}
