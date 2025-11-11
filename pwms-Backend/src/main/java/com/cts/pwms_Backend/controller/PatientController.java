package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.service.PatientService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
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
        log.debug("getPatientDashboardDetails called patientId={}", id);
        PatientDashboardDto patientData = patientService.getPatientDashboardDetails(id);
        if (patientData == null) {
            log.warn("getPatientDashboardDetails null patientId={}", id);
        } else {
            log.info("getPatientDashboardDetails success patientId={}", id);
        }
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
        log.debug("getUnacceptedRequests called patientId={}", id);
        RequestDto patientData = patientService.getUnacceptedRequests(id);
        if (patientData == null) {
            log.warn("getUnacceptedRequests null patientId={}", id);
        } else {
            log.info("getUnacceptedRequests success patientId={}", id);
        }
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
        log.debug("editProfile called patientId={}", requestDto.id());
        PatientDto patientData = patientService.editProfile(requestDto.id(), requestDto.medicalHistory(), requestDto.mobile());
        if (patientData == null) {
            log.warn("editProfile null patientId={}", requestDto.id());
        } else {
            log.info("editProfile success patientId={}", requestDto.id());
        }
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

        log.debug("createPlanRequest called");
        RequestDto newRequest = patientService.createPlanRequest(requestDto);
        if (newRequest == null) {
            log.warn("createPlanRequest result null");
        } else {
            log.info("createPlanRequest success");
        }
        ApiResponse<RequestDto> response = new ApiResponse<>(true, "Plan request created successfully!", newRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
