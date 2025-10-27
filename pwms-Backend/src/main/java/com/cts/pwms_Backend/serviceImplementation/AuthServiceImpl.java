package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.enums.ErrorConstant;
import com.cts.pwms_Backend.exception.InvalidMobileNumberException;
import com.cts.pwms_Backend.exception.MobileNumberAlreadyExistException;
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
    private DoctorDao doctorDao;
    @Autowired
    private PatientDao patientDao;

    public List<Doctor> getAllDoctors() {

        return doctorDao.findAll();
    }

    public List<Doctor> getAllDoctorDetails() {

        return doctorDao.findAll();
    }

    public List<Patient> getAllPatient() {
        return patientDao.findAll();


    }

    public List<Patient> getAllPatientDetails() {

        return patientDao.findAll();
    }

    @Override
    public DoctorSignUpResponseDto registerDoctor(DoctorSignUpRequestDto req){

        Optional<Doctor> doc=doctordao.findByMobile(req.mobile());
        if(doc.isEmpty())
        {
            throw new MobileNumberAlreadyExistException(ErrorConstant.Mobile_Number_EXCEPTION);
        }


        Doctor dt = Doctor.builder()
                .fname(req.fname())
                .lname(req.lname())
                .totalExperience(req.totalExperience())
                .mobile(req.mobile())
                .password(req.password())
                .build();
        Doctor savedDoctor = doctorDao.save(dt);

        return DoctorSignUpResponseDto.builder()
                .doctorId(savedDoctor.getId())
                .fname(savedDoctor.getFname())
                .lname(savedDoctor.getLname())
                .totalExperience(savedDoctor.getTotalExperience())
                .mobile((savedDoctor.getMobile()))

                .build();

    }

    public DoctorLoginResponseDto loginDoctor(DoctorLoginRequestDto request) {
        Optional<Doctor> doctorOpt = doctorDao.findByMobileAndPassword(request.mobile(), request.password());

        if (doctorOpt.isEmpty()) {
            throw new InvalidMobileNumberException(ErrorConstant.INVALID_CREDENTIALS);
        }

        Doctor doctor = doctorOpt.get();

        return DoctorLoginResponseDto.builder()
                .mobile(doctor.getMobile())
                .build();
    }
    public PatientSignUpResponseDto registerPatient(PatientSignUpRequestDto requests){
        Optional<Patient> pat=patientdao.findByMobile((requests.mobile()));

        if(pat.isEmpty()) {
            throw new MobileNumberAlreadyExistException(ErrorConstant.Mobile_Number_EXCEPTION);


        }


        Patient pt = Patient.builder()
                .fname(requests.fname())
                .lname(requests.lname())
                .age(requests.age())
                .mobile(requests.mobile())
                .password(requests.password())
                .medicalHistory(requests.medicalHistory())
                .build();
        Patient savePatient = patientDao.save(pt);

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
        Optional<Patient> patientOpt = patientDao.findByMobileAndPassword(request.mobile(), request.password());

        if (patientOpt.isEmpty()) {
            throw new InvalidMobileNumberException(ErrorConstant.INVALID_CREDENTIALS);
        }

        Patient patient = patientOpt.get();

        return PatientLoginResponseDto.builder()
                .mobile(patient.getMobile())
                .build();
    }


    public String changeDoctorPassword(ChangePasswordRequestDto changePasswordRequestDto) {
        Long doctorMobile = changePasswordRequestDto.mobile();
        Optional<Doctor> doctorOpt = doctorDao.findByMobile(doctorMobile);
        doctorOpt.orElseThrow();
        Doctor doctor = doctorOpt.get();
        doctor.setPassword(changePasswordRequestDto.newPassword());
        doctorDao.save(doctor);
        return "New Password Saved Successfully!";
    }
}
