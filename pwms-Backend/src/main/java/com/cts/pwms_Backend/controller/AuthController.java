package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for authentication-related endpoints such as doctor and patient registration, login, and password management.
 * <p>
 * Handles API requests for user authentication and registration, and delegates business logic to the AuthService.
 * </p>
 *
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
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
        log.debug("registerDoctor called");
        DoctorSignUpResponseDto doctorSignUpResponseDto = authService.registerDoctor(doctorSingUpRequestDto);
        log.info("registerDoctor success");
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
        log.debug("getAllDoctors called");
        List<Doctor> doctors = authService.getAllDoctors();
        ApiResponse<List<Doctor>> response = new ApiResponse<>(true, "Doctor details fetched Successfully", doctors);
        if (doctors == null || doctors.isEmpty()) {
            log.warn("getAllDoctors empty result");
        } else {
            log.info("getAllDoctors success count={}", doctors.size());
        }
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
        log.debug("loginDoctor called");
        DoctorLoginResponseDto doctorLoginResponseDto = authService.loginDoctor(doctorLoginRequestDto);
        log.info("loginDoctor success");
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
        log.debug("registerPatient called");
        PatientSignUpResponseDto patientSignUpResponseDto = authService.registerPatient(patientSingUpRequestDto);
        log.info("registerPatient success");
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
        log.debug("loginPatient called");
        PatientLoginResponseDto patientLoginResponseDto = authService.loginPatient(patientLoginRequestDto);
        log.info("loginPatient success");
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
        log.debug("getAllPatientDetails called");
        List<Patient> patients = authService.getAllPatientDetails();
        if (patients == null || patients.isEmpty()) {
            log.warn("getAllPatientDetails empty result");
        } else {
            log.info("getAllPatientDetails success count={}", patients.size());
        }
        ApiResponse<List<Patient>> response = new ApiResponse<>(true, "Patient Details Fetched  Successfully", patients);
        return ResponseEntity.ok().body(response);
    }

    /**
     * @author Aryan Goel
     * Changes the password for a user (doctor or patient).
     *
     * @param changePasswordRequestDto the change password request payload
     * @return a message indicating the result of the password change

     */
    @PatchMapping("/changepassword")
    public String changePassword(@Valid @RequestBody ChangePasswordRequestDto changePasswordRequestDto) {
        log.debug("changePassword called");
        String result = authService.changePassword(changePasswordRequestDto);
        log.info("changePassword success");
        return result;
    }

}
