package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dao.WellnessPlanAssignDao;
import com.cts.pwms_Backend.dao.WellnessPlanDao;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.enums.ErrorConstant;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.WellnessPlan;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DoctorServiceImpl implements DoctorService {
    @Autowired
    private WellnessPlanServiceImpl wellnessPlanService;

    @Autowired
    private WellnessPlanAssignDao wellnessPlanAssignDao;

    @Autowired
    private PatientDao patientDao;
    @Autowired
    private WellnessPlanDao wellnessPlanDao;

    @Override
    public WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto)  {
        Optional<Patient> checkPatientOpt = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId());

        checkPatientOpt.orElseThrow(()->
                new EntityNotFoundException(ErrorConstant.PATIENT_NOT_FOUND_EXCEPTION));
        WellnessPlan createdPlan = wellnessPlanService.createWellnessPlan(createAndAssignWellnessPlanRequestDto);

        return wellnessPlanService.assignWellnessPlan(createdPlan, checkPatientOpt.get());
    }


    @Override
    public WellnessPlanAssign assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto) {

        Patient patient = patientDao.findById(assignPlanRequestDto.patientId())
                .orElseThrow(() -> {
                    return new EntityNotFoundException(ErrorConstant.PATIENT_NOT_FOUND_EXCEPTION);
                });

        WellnessPlan planToAssign = wellnessPlanDao.findById(assignPlanRequestDto.planId())
                .orElseThrow(() -> {return new EntityNotFoundException(ErrorConstant.WELLLNESSPLAN_NOT_FOUND_EXCEPTION);});


        return wellnessPlanService.assignWellnessPlan(planToAssign, patient);
    }





}

