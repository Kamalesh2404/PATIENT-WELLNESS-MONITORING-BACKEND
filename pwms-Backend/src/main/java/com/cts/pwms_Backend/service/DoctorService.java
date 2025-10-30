package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.model.WellnessPlanAssign;

import java.util.List;

public interface DoctorService {

    PatientAdherenceResponseDto calculateAdherence(int patientId);

    WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto);

    DoctorSignUpResponseDto editProfile(int id, Long mobile);

    WellnessPlanAssign assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto);

    DoctorDashboardResponseDto getDoctorDashboardData(int doctorId);

    List<RequestDto> getPendingPlanRequests(Category category);

    RequestDto acceptPlanRequest(RequestAcceptDto requestAcceptDto);


}