package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for authentication-related endpoints such as doctor and patient registration, login, and password management.
 * <p>
 * Handles API requests for user authentication and registration, and delegates business logic to the AuthService.
 * </p>
 *
 * @author Kusuma Kumari Konduru
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Registers a new doctor in the system.
     *
     * @param doctorSingUpRequestDto the doctor registration request payload
     * @return ApiResponse containing the registered doctor details
     */
    @PostMapping("/doctor-register")
    public ResponseEntity<ApiResponse<DoctorSignUpResponseDto>> registerDoctor(@Valid @RequestBody DoctorSignUpRequestDto doctorSingUpRequestDto) {
        DoctorSignUpResponseDto doctorSignUpResponseDto = authService.registerDoctor(doctorSingUpRequestDto);
        ApiResponse<DoctorSignUpResponseDto> response = new ApiResponse<>(true, "Doctor Register Successfully", doctorSignUpResponseDto);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all registered doctors.
     *
     * @return ApiResponse containing a list of all doctors
     */
    @GetMapping("/doctor-all")
    public ResponseEntity<ApiResponse<List<Doctor>>> getAllDoctors() {
        ApiResponse<List<Doctor>> response = new ApiResponse<>(true, "Doctor details fetched Successfully", authService.getAllDoctors());
        return ResponseEntity.ok().body(response);
    }

    /**
     * Authenticates a doctor and returns login details.
     *
     * @param doctorLoginRequestDto the doctor login request payload
     * @return ApiResponse containing doctor login response
     */
    @PostMapping("/login-doctor")
    public ResponseEntity<ApiResponse<DoctorLoginResponseDto>> loginDoctor(@Valid @RequestBody DoctorLoginRequestDto doctorLoginRequestDto) {
        DoctorLoginResponseDto doctorLoginResponseDto = authService.loginDoctor(doctorLoginRequestDto);
        ApiResponse<DoctorLoginResponseDto> response = new ApiResponse<>(true, "Doctor Login Successfully", doctorLoginResponseDto);
        return ResponseEntity.ok(response);
    }

    /**
     * Registers a new patient in the system.
     *
     * @param patientSingUpRequestDto the patient registration request payload
     * @return ApiResponse containing the registered patient details
     */
    @PostMapping("/register-patient")
    public ResponseEntity<ApiResponse<PatientSignUpResponseDto>> registerPatient(@Valid @RequestBody PatientSignUpRequestDto patientSingUpRequestDto) {
        PatientSignUpResponseDto patientSignUpResponseDto = authService.registerPatient(patientSingUpRequestDto);
        ApiResponse<PatientSignUpResponseDto> response = new ApiResponse<>(true, "Patient Register Successfully", patientSignUpResponseDto);
        return ResponseEntity.ok(response);
    }

    /**
     * Authenticates a patient and returns login details.
     *
     * @param patientLoginRequestDto the patient login request payload
     * @return ApiResponse containing patient login response
     */
    @PostMapping("/login-patient")
    public ResponseEntity<ApiResponse<PatientLoginResponseDto>> loginPatient(@Valid @RequestBody PatientLoginRequestDto patientLoginRequestDto) {
        PatientLoginResponseDto patientLoginResponseDto = authService.loginPatient(patientLoginRequestDto);
        ApiResponse<PatientLoginResponseDto> response = new ApiResponse<>(true, " Patient Login Successfully", patientLoginResponseDto);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all registered patient details.
     *
     * @return ApiResponse containing a list of all patients
     */
    @GetMapping("/patient-details")
    public ResponseEntity<ApiResponse<List<Patient>>> getAllPatientDetails() {
        ApiResponse<List<Patient>> response = new ApiResponse<>(true, "Patient Details Fetched  Successfully", authService.getAllPatientDetails());
        return ResponseEntity.ok().body(response);
    }

    /**
     * Changes the password for a user (doctor or patient).
     *
     * @param changePasswordRequestDto the change password request payload
     * @return a message indicating the result of the password change

     */
    @PatchMapping("/changepassword")
    public String changePassword(@RequestBody ChangePasswordRequestDto changePasswordRequestDto) {
        return authService.changePassword(changePasswordRequestDto);
    }

}
