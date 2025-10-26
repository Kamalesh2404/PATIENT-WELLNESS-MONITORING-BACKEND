package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.Request;

import lombok.Builder;

import java.util.List;

@Builder
public record DoctorDashboardResponseDto(
        List<Patient> assignedPatients,
        List<Patient> unassignedPatients,
        List<Request> matchingRequests
) {}
