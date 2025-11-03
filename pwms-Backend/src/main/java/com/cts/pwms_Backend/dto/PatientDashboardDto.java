package com.cts.pwms_Backend.dto;

import java.util.List;

public record PatientDashboardDto(
        DoctorDto assignedDoctor,
        WellnessPlanDto wellnessPlan,
        List<TrackerDTO> todayTasks


) {
}
