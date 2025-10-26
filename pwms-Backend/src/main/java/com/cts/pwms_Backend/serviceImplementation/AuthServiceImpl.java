package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.AuthService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;



@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private DoctorDao doctordao;
    @Autowired
    private PatientDao patientdao;

    public List<Doctor> getAllDoctors() {

        return doctordao.findAll();
    }
    public List<Doctor> getAllDoctorDetails(){

        return doctordao.findAll();
    }
    public List<Patient> getAllPatient(){
        return patientdao.findAll();


    }
    public List<Patient> getAllPatientDetails(){

        return patientdao.findAll();
    }
    @Override
    public DoctorSignUpResponseDto registerDoctor(DoctorSignUpRequestDto req){

        if(req.fname()==null || req.fname().isEmpty()){
            throw new EntityNotFoundException("First name is required");
        }



        Doctor dt=Doctor.builder()
                .fname(req.fname())
                .lname(req.lname())
                .totalExperience(req.totalExperience())
                .mobile(req.mobile())
                .password(req.password())
                .build();
        Doctor savedDoctor=doctordao.save(dt);

        return DoctorSignUpResponseDto.builder()
                .doctorId(savedDoctor.getId())
                .fname(savedDoctor.getFname())
                .lname(savedDoctor.getLname())
                .totalExperience(savedDoctor.getTotalExperience())
                .mobile((savedDoctor.getMobile()))

                .build();

    }
    public DoctorLoginResponseDto loginDoctor(DoctorLoginRequestDto request) {
        Optional<Doctor> doctorOpt = doctordao.findByMobileAndPassword(request.mobile(), request.password());

        if (doctorOpt.isEmpty()) {
            throw new EntityNotFoundException("Invalid mobile number or password");
        }

        Doctor doctor = doctorOpt.get();

        return DoctorLoginResponseDto.builder()
                .mobile(doctor.getMobile())
                .build();
    }
    public PatientSignUpResponseDto registerPatient(PatientSignUpRequestDto requests){
        if(requests.fname()==null || requests.fname().isEmpty()){
            throw new EntityNotFoundException("First name is required");
        }


        Patient pt=Patient.builder()
                .fname(requests.fname())
                .lname(requests.lname())
                .age(requests.age())
                .mobile(requests.mobile())
                .password(requests.password())
                .medicalHistory(requests.medicalHistory())
                .build();
        Patient savePatient=patientdao.save(pt);

        return PatientSignUpResponseDto.builder()
                .patientId(savePatient.getId())
                .fname(savePatient.getFname())
                .lname(savePatient.getLname())
                .age(savePatient.getAge())
                .mobile(savePatient.getMobile())

                .medicalHistory(savePatient.getMedicalHistory())
                .build();
    }
    public PatientLoginResponseDto loginPatient(PatientLoginRequestDto request) {
        Optional<Patient> patientOpt = patientdao.findByMobileAndPassword(request.mobile(), request.password());

        if (patientOpt.isEmpty()) {
            throw new EntityNotFoundException("Invalid mobile number or password");
        }

        Patient patient = patientOpt.get();

        return PatientLoginResponseDto.builder()
                .mobile(patient.getMobile())
                .build();
    }







}
