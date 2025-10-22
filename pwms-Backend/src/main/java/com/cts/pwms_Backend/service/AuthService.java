package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.*;

public interface AuthService {


    String changeDoctorPassword(ChangePasswordRequestDto changePasswordRequestDto);
    DoctorSignUpResponseDto registerDoctor(DoctorSignUpRequestDto doctorSingUpRequestDto);
    DoctorLoginResponseDto loginDoctor(DoctorLoginRequestDto doctorLoginRequestDto);
    PatientSignUpResponseDto registerPatient(PatientSignUpRequestDto patientSingUpRequestDto);
    PatientLoginResponseDto loginPatient(PatientLoginRequestDto patientLoginRequestDto);
}
