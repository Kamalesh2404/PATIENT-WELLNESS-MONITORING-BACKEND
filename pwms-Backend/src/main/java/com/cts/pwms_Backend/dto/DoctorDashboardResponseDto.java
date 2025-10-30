package com.cts.pwms_Backend.dto;



import lombok.Builder;

import java.util.List;

@Builder
public record DoctorDashboardResponseDto(
        List<PatientDto> assignedPatients,
        List<PatientDto> unassignedPatients
) {}
