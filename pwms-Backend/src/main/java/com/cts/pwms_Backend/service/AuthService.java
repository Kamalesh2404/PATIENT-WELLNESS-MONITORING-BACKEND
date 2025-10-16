package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.Doctor;

public interface AuthService {



    DoctorSingUpResponseDto registerDoctor(DoctorSingUpRequestDto doctorSingUpRequestDto);
    DoctorLoginResponseDto loginDoctor(DoctorLoginRequestDto doctorLoginRequestDto);
    PatientSingUpResponseDto registerPatient(PatientSingUpRequestDto patientSingUpRequestDto);
    PatientLoginResponseDto loginPatient(PatientLoginRequestDto patientLoginRequestDto);
}
