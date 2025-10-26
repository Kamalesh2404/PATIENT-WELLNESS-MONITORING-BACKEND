package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.exception.PatientNotFoundException;
import com.cts.pwms_Backend.exception.ResourceNotFoundException;
import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dao.WellnessPlanAssignDao;
import com.cts.pwms_Backend.dao.WellnessPlanDao;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;

import com.cts.pwms_Backend.dto.DoctorSignUpResponseDto;
import com.cts.pwms_Backend.model.Doctor;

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

    @Autowired
    private DoctorDao doctorDao;

    @Override
    public WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto)  {
        Optional<Patient> checkPatientOpt = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId());

        checkPatientOpt.orElseThrow(()-> new PatientNotFoundException("Patient Not Found"));
        WellnessPlan createdPlan = wellnessPlanService.createWellnessPlan(createAndAssignWellnessPlanRequestDto);

        return wellnessPlanService.assignWellnessPlan(createdPlan, checkPatientOpt.get());
    }


    public DoctorSignUpResponseDto editProfile(int id, Long mobile) {

        Doctor doctor = doctorDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));

        doctor.setMobile(mobile);
            doctor = doctorDao.save(doctor);

            return new DoctorSignUpResponseDto(
                    doctor.getId(),
                    doctor.getFname(),
                    doctor.getLname(),
                    doctor.getTotalExperience(),
                    doctor.getMobile()
            );
        }

    @Override
    public WellnessPlanAssign assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto) {
        return null;
    }


}



