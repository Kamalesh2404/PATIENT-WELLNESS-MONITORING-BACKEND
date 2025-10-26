package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.Exception.ResourceNotFoundException;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dto.PatientDto;
import com.cts.pwms_Backend.dto.PatientSignUpResponseDto;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PatientServiceImpl  {

    @Autowired
    private PatientDao patientDao;

    public PatientDto editProfile(int id, String s) {

        Patient patient = patientDao.findById(id)
                .orElseThrow(()->  new ResourceNotFoundException("No patient with id of "+id));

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
}

