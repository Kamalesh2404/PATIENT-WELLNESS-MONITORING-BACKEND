package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.AuthService;
import com.cts.pwms_Backend.serviceImplementation.AuthServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthServiceImpl authService;

//    Doctor-SingUP
    @PostMapping("/doctor-register")
    public DoctorSingUpResponseDto registerDoctor(@RequestBody DoctorSingUpRequestDto doctorSingUpRequestDto){
        return authService.registerDoctor(doctorSingUpRequestDto);
    }


    @GetMapping("/doctor-all")
    public List<Doctor> getAllDoctors() {
        return authService.getAllDoctors();
    }



//   Doctor-Login
    @PostMapping("/login-doctor")
    public DoctorLoginResponseDto loginDoctor(@RequestBody DoctorLoginRequestDto request) {
        return authService.loginDoctor(request);
    }

    @GetMapping("/Doctor-details")
    public List<Doctor> getAllDoctorDetails() {
        return authService.getAllDoctorDetails();
    }
//    Patient-SingUp

    @PostMapping("/register-patient")
    public PatientSingUpResponseDto registerPatient(@RequestBody PatientSingUpRequestDto patientSingUpRequestDto){
        return authService.registerPatient(patientSingUpRequestDto);
    }


    @GetMapping("/all-detail")
    public List<Patient> getAllPatient(){
        return authService.getAllPatient();
    }
//   Patient-Login
    @PostMapping("/Login-patient")
    public PatientLoginResponseDto loginPatient(@RequestBody PatientLoginRequestDto patientLoginRequestDto){
        return authService.loginPatient(patientLoginRequestDto);
    }
    @GetMapping("/patient-details")
    public List<Patient> getAllPatientDetails(){
        return authService.getAllPatientDetails();
    }











}
