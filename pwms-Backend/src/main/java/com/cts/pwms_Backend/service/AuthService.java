package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;

import java.util.List;

public interface AuthService {

    String changePassword(ChangePasswordRequestDto changePasswordRequestDto);
    DoctorSignUpResponseDto registerDoctor(DoctorSignUpRequestDto doctorSignUpRequestDto);
    DoctorLoginResponseDto loginDoctor(DoctorLoginRequestDto doctorLoginRequestDto);
    PatientSignUpResponseDto registerPatient(PatientSignUpRequestDto patientSingUpRequestDto);
    PatientLoginResponseDto loginPatient(PatientLoginRequestDto patientLoginRequestDto);

    List<Doctor> getAllDoctors();

    List<Patient> getAllPatientDetails();
//    void setNewPasswordForDoctor(Long mobile, String newPassword);
//    void setNewPasswordForPatient(Long mobile, String newPassword);

}
