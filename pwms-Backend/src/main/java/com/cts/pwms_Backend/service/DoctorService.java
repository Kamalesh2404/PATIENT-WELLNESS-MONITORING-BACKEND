package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.WellnessPlanAssign;

public interface DoctorService {

    PatientAdherenceResponseDto calculateAdherence(int patientId);

    CreateAndAssignWellnessPlanResponseDto createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto);

    DoctorSignUpResponseDto editProfile(int id, Long mobile);

    AssignPlanResponseDto assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto);

    DoctorDashboardResponseDto getDoctorDashboardData(int doctorId);


}