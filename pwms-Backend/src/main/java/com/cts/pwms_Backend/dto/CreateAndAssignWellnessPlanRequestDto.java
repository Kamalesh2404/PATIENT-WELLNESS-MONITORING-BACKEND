package com.cts.pwms_Backend.dto;

public record CreateAndAssignWellnessPlanRequestDto(
        String planName,
        int days,
        String[][] tasks,
        int patientId)
{
}

