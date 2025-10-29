package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.WellnessPlanAssignDao;
import com.cts.pwms_Backend.dao.WellnessPlanTaskDao;
import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.*;
import com.cts.pwms_Backend.projection.DoctorSummary;
import com.cts.pwms_Backend.service.PatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.print.Doc;
import java.util.List;

@Slf4j
@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientDao patientDao;

    @Autowired
    private DoctorDao doctorDao;

    @Autowired
    private WellnessPlanAssignDao wellnessPlanAssignDao;

    @Autowired
    private WellnessPlanTaskDao wellnessPlanTaskDao;



    public PatientDto editProfile(int id, String s) {

        Patient patient = patientDao.findById(id)
                .orElseThrow(()->  new EntityNotFoundException("No patient with id of "+id));

        patient.setMedicalHistory(s);
        Patient patient1 = patientDao.save(patient);
        return new PatientDto(
                patient1.getId(),
                patient1.getFname(),
                patient1.getLname(),
                patient1.getAge(),
                patient1.getMobile(),
                patient1.getMedicalHistory()
        );


    }

    public PatientDashboardDto getPatientDashboardDetails(int id) {

        WellnessPlanAssign wellnessPlanAssign = wellnessPlanAssignDao.findByPatientId(id);


        Doctor doctor = wellnessPlanAssign.getDoctor();
        DoctorDto doctorDto= new DoctorDto(doctor.getId(), doctor.getFname(), doctor.getLname(), doctor.getTotalExperience(), doctor.getMobile());

        WellnessPlan wellnessPlan=wellnessPlanAssign.getWellnessPlan();



       List<TaskDto> taskDtos = wellnessPlanTaskDao.findByWellnessPlanId(wellnessPlan.getId());

        WellnessPlanDto wellnessPlanDto = new WellnessPlanDto(wellnessPlan.getId(), wellnessPlan.getPlanName(), wellnessPlan.getDays(),taskDtos);



        return new PatientDashboardDto(doctorDto,wellnessPlanDto);


    }
}

