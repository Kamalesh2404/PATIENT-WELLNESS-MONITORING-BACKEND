package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.*;

public interface AuthService {

//    String changePassword(ChangePasswordRequestDto changePasswordRequestDto);

    DoctorSignUpResponseDto registerDoctor(DoctorSignUpRequestDto doctorSignUpRequestDto);
    DoctorLoginResponseDto loginDoctor(DoctorLoginRequestDto doctorLoginRequestDto);
    PatientSignUpResponseDto registerPatient(PatientSignUpRequestDto patientSingUpRequestDto);
    PatientLoginResponseDto loginPatient(PatientLoginRequestDto patientLoginRequestDto);
//    void setNewPasswordForDoctor(Long mobile, String newPassword);
//    void setNewPasswordForPatient(Long mobile, String newPassword);

}
