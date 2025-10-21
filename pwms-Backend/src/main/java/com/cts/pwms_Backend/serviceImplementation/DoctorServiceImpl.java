package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.exception.PatientNotFoundException;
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
    private PatientDao patientDao;

    @Override
    public WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto)  {
        Optional<Patient> checkPatientOpt = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId());

        checkPatientOpt.orElseThrow(()-> new PatientNotFoundException("Patient Not Found"));
        WellnessPlan createdPlan = wellnessPlanService.createWellnessPlan(createAndAssignWellnessPlanRequestDto);

        return wellnessPlanService.assignWellnessPlan(createdPlan, checkPatientOpt.get());
    }
    public WellnessPlanAssign assignWellnessPlan(WellnessPlanAssign wellnessPlanAssign) {
        return wellnessPlanService.assignWellnessPlan(
                wellnessPlanAssign.getWellnessPlan(),
                wellnessPlanAssign.getPatient()
        );
    }
}
