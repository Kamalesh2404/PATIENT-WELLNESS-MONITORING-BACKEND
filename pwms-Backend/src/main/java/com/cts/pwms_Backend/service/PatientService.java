package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.CreateRequestDto;
import com.cts.pwms_Backend.dto.RequestDto;
import com.cts.pwms_Backend.model.PatientNotification;

import com.cts.pwms_Backend.dto.PatientDashboardDto;
import com.cts.pwms_Backend.dto.PatientDto;

public interface PatientService {
    PatientDto editProfile(int id, String s, Long mobile);

    PatientDashboardDto getPatientDashboardDetails(int id);

    RequestDto createPlanRequest(CreateRequestDto requestDto);

    RequestDto getUnacceptedRequests(int id);
}
