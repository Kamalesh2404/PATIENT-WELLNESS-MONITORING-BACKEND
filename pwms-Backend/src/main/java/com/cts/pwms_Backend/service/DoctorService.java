package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.dto.DoctorDashboardResponseDto;
import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.dto.PatientAdherenceResponseDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

public interface DoctorService {
  
    PatientAdherenceResponseDto calculateAdherence(int patientId);

    WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) throws Exception;

    DoctorDashboardResponseDto getDoctorDashboardData(int doctorId);

    WellnessPlanAssign assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto);

}