package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.serviceImplementation.AuthServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthServiceImpl authService;

//    Doctor-SignUP
    @PostMapping("/doctor-register")
    public DoctorSignUpResponseDto registerDoctor(@RequestBody DoctorSignUpRequestDto doctorSingUpRequestDto){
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
//    Patient-SignUp

    @PostMapping("/register-patient")
    public PatientSignUpResponseDto registerPatient(@RequestBody PatientSignUpRequestDto patientSingUpRequestDto){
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


    @PatchMapping("/changedoctorpassword")
    public String changeDoctorPassword(@RequestBody ChangePasswordRequestDto changePasswordRequestDto){
        return authService.changeDoctorPassword(changePasswordRequestDto);

    }









}
