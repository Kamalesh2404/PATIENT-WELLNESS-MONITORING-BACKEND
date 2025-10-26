package com.cts.pwms_Backend.service;


import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.dto.DoctorSignUpResponseDto;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


public interface DoctorService {

    WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) throws Exception;
    DoctorSignUpResponseDto editProfile(int id,Long mobile);

    WellnessPlanAssign assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto);
}