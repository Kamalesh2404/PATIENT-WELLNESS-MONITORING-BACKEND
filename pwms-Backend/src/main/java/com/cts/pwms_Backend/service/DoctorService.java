package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

public interface DoctorService {

    PatientAdherenceResponseDto calculateAdherence(int patientId);

    WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) throws Exception;
    DoctorSignUpResponseDto editProfile(int id, Long mobile);

    WellnessPlanAssign assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto);

    DoctorDashboardResponseDto getDoctorDashboardData(int doctorId);


}