package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.service.PatientService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for patient-related endpoints, including dashboard, profile editing, and plan requests.
 * <p>
 * Handles API requests for patient operations and delegates business logic to the PatientService.
 * </p>
 *
 *
 */
@RestController
@RequestMapping("/api/v1/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;

    /**
     * Retrieves dashboard details for a patient.
     *
     * @param id the ID of the patient
     * @return ApiResponse containing patient dashboard data
     */
    @GetMapping("{id}/dashboard")
    private ResponseEntity<ApiResponse<PatientDashboardDto>> getPatientDashboardDetails(@PathVariable int id){
        PatientDashboardDto patientData = patientService.getPatientDashboardDetails(id);
        ApiResponse<PatientDashboardDto> response = new ApiResponse<>(true, "Data fetched successfully!", patientData);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * @author Aryan Goel
     * Retrieves unaccepted plan requests for a patient.
     *
     * @param id the ID of the patient
     * @return ApiResponse containing unaccepted request data
     */
    @GetMapping("/getUnacceptedRequests/{id}")
    private ResponseEntity<ApiResponse<RequestDto>> getUnacceptedRequests(@PathVariable int id){
        RequestDto patientData = patientService.getUnacceptedRequests(id);
        ApiResponse<RequestDto> response = new ApiResponse<>(true, "Data fetched successfully!", patientData);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Edits the profile of a patient.
     *
     * @param requestDto the profile edit request payload
     * @return ApiResponse containing the updated patient profile
     */
    @PatchMapping("/profile/edit")
    private ResponseEntity<ApiResponse<PatientDto>> editProfile(@Valid @RequestBody PatientEditProfileRequestDto requestDto){
        PatientDto patientData = patientService.editProfile(requestDto.id(),requestDto.medicalHistory(), requestDto.mobile());
        ApiResponse<PatientDto> response = new ApiResponse<>(true, "Data fetched successfully!", patientData);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * @author Aryan Goel
     * Creates a new plan request for a patient.
     *
     * @param requestDto the plan request payload
     * @return ApiResponse containing the created request details
     */
    @PostMapping("/request-plan")
    public ResponseEntity<ApiResponse<RequestDto>> createPlanRequest(
           @Valid @RequestBody CreateRequestDto requestDto) {
        RequestDto newRequest = patientService.createPlanRequest(requestDto);
        ApiResponse<RequestDto> response = new ApiResponse<>(true, "Plan request created successfully!", newRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
