package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

//    Doctor-SignUP
    @PostMapping("/doctor-register")
    public ResponseEntity<ApiResponse<DoctorSignUpResponseDto>> registerDoctor(@Valid @RequestBody DoctorSignUpRequestDto doctorSingUpRequestDto){
        DoctorSignUpResponseDto doctorSignUpResponseDto=authService.registerDoctor(doctorSingUpRequestDto);

        ApiResponse<DoctorSignUpResponseDto> response=new ApiResponse<>(true,"Doctor Register Successfully",doctorSignUpResponseDto);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/doctor-all")
    public ResponseEntity<ApiResponse<List<Doctor>>> getAllDoctors() {

        ApiResponse<List<Doctor>> response = new ApiResponse<>(true, "Doctor details fetched Successfully", authService.getAllDoctors());

        return ResponseEntity.ok().body(response);


    }

//   Doctor-Login
    @PostMapping("/login-doctor")
    public ResponseEntity<ApiResponse<DoctorLoginResponseDto>> loginDoctor(@Valid @RequestBody DoctorLoginRequestDto doctorLoginRequestDto) {

        DoctorLoginResponseDto doctorLoginResponseDto=authService.loginDoctor(doctorLoginRequestDto);
        ApiResponse<DoctorLoginResponseDto> response=new ApiResponse<>(true,"Doctor Login Successfully",doctorLoginResponseDto);
        return ResponseEntity.ok(response);
    }


    //    Patient-SignUp

    @PostMapping("/register-patient")
    public ResponseEntity<ApiResponse<PatientSignUpResponseDto>> registerPatient(@Valid @RequestBody PatientSignUpRequestDto patientSingUpRequestDto){
        PatientSignUpResponseDto patientSignUpResponseDto=authService.registerPatient(patientSingUpRequestDto);

        ApiResponse<PatientSignUpResponseDto> response=new ApiResponse<>(true,"Patient Register Successfully",patientSignUpResponseDto);
        return ResponseEntity.ok(response);
    }




//   Patient-Login
    @PostMapping("/Login-patient")
    public ResponseEntity<ApiResponse<PatientLoginResponseDto>> loginPatient(@Valid @RequestBody PatientLoginRequestDto patientLoginRequestDto){

        PatientLoginResponseDto patientLoginResponseDto=authService.loginPatient(patientLoginRequestDto);

        ApiResponse<PatientLoginResponseDto> response = new ApiResponse<>(true, " Patient Login Successfully", patientLoginResponseDto);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/patient-details")
    public ResponseEntity<ApiResponse<List<Patient>>> getAllPatientDetails(){
        ApiResponse<List<Patient>> response = new ApiResponse<>(true, "Patient Details Fetched  Successfully",authService.getAllPatientDetails());
        return ResponseEntity.ok().body(response);
    }


    @PatchMapping("/changepassword")
    public String changeDoctorPassword(@RequestBody ChangePasswordRequestDto changePasswordRequestDto){
        return authService.changePassword(changePasswordRequestDto);

    }

}
