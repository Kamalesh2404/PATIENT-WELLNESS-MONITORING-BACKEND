package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.ApiResponse;

import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.service.DoctorService;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.serviceImplementation.WellnessPlanServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
/**
 * Controller for doctor-related endpoints, including plan assignment, dashboard, and patient management.
 * <p>
 * Handles API requests for doctor operations and delegates business logic to the DoctorService.
 * </p>
 *
 * @since November 10, 2025
 */



@RestController
@RequestMapping("/api/v1/doctor")
@RequiredArgsConstructor
@Slf4j
public class DoctorController {

    private final DoctorService doctorService;

    /**
     * Calculates and retrieves overall adherence data for a patient.
     *
     * @param patientId the ID of the patient
     * @return ApiResponse containing adherence data
     */
    @GetMapping("/adherence/{patientId}")
    public ResponseEntity<ApiResponse<PatientAdherenceResponseDto>> overallAdherenceCalculator(@PathVariable int patientId) {
        log.debug("overallAdherenceCalculator called patientId={}", patientId);
        PatientAdherenceResponseDto adherenceData = doctorService.calculateAdherence(patientId);
        log.info("overallAdherenceCalculator success patientId={}", patientId);
        ApiResponse<PatientAdherenceResponseDto> response = new ApiResponse<>(true, "Data fetched successfully", adherenceData);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Creates and assigns a wellness plan to a patient.
     *
     * @param createAndAssignWellnessPlanRequestDto the request payload for creating and assigning a plan
     * @return ApiResponse containing the created and assigned plan details
     *  @author Kusuma Kumari Konduru
     */
    @PostMapping("/createAndAssignPlan")
    public ResponseEntity<ApiResponse<CreateAndAssignWellnessPlanResponseDto>> createAndAssignWellnessPlan(@Valid @RequestBody CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) {
        log.debug("createAndAssignWellnessPlan called");
        CreateAndAssignWellnessPlanResponseDto responseDto = doctorService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);
        log.info("createAndAssignWellnessPlan success");
        ApiResponse<CreateAndAssignWellnessPlanResponseDto> response =
                new ApiResponse<>(true, "createAndAssignPlan Successfully", responseDto);
        return ResponseEntity.ok(response);
    }

    /**
     * Edits the profile of a doctor.
     *
     * @param id the ID of the doctor
     * @param doctorEditProfileRequestDto the profile edit request payload
     * @return ApiResponse containing the updated doctor profile
     */
    @PatchMapping("{id}/edit-profile")
    public ResponseEntity<ApiResponse<DoctorSignUpResponseDto>> editProfile(@PathVariable int id, @Valid @RequestBody DoctorEditProfileRequestDto doctorEditProfileRequestDto) {
        log.debug("editProfile called doctorId={}", id);
        DoctorSignUpResponseDto doctorSignUpResponseDto = doctorService.editProfile(id, doctorEditProfileRequestDto.mobile());
        log.info("editProfile success doctorId={}", id);
        ApiResponse<DoctorSignUpResponseDto> response = new ApiResponse<>(true, "Profile Edited", doctorSignUpResponseDto);
        return ResponseEntity.ok(response);
    }
    /**
     * Assigns a wellness plan to a patient.
     *
     * @param assignPlanRequestDto the plan assignment request payload
     * @return ApiResponse containing the assignment result
     * @author Kusuma Kumari Konduru
     */
    @PostMapping("/assign-plan")
    public ResponseEntity<ApiResponse<AssignPlanResponseDto>> assignWellnessPlan(@Valid @RequestBody AssignPlanRequestDto assignPlanRequestDto) {
        log.debug("assignWellnessPlan called patientId={}", assignPlanRequestDto.patientId());

        AssignPlanResponseDto assignPlanResponseDto = doctorService.assignWellnessPlan(assignPlanRequestDto);
        log.info("assignWellnessPlan success patientId={}", assignPlanRequestDto.patientId());
        ApiResponse<AssignPlanResponseDto> response = new ApiResponse<>(
                true,
                "Wellness Plan Assigned Successfully",
                assignPlanResponseDto
        );
        return ResponseEntity.ok(response);
    }

    @Autowired
    private WellnessPlanServiceImpl wellnessPlanService;

    /**
     * @author Aryan Goel
     * Retrieves dashboard data for a doctor.
     *
     * @param doctorId the ID of the doctor
     * @return ApiResponse containing dashboard data
     */
    @GetMapping("/dashboard/{doctorId}")
    public ResponseEntity<ApiResponse<DoctorDashboardResponseDto>> getDashboard(@PathVariable int doctorId) {
        log.debug("getDashboard called doctorId={}", doctorId);
        DoctorDashboardResponseDto dashboard = doctorService.getDoctorDashboardData(doctorId);
        log.info("getDashboard success doctorId={}", doctorId);
        ApiResponse<DoctorDashboardResponseDto> response = new ApiResponse<>(true,
                "Data fetched successfully",
                dashboard);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * @author Aryan Goel
     * Retrieves pending plan requests for a given category.
     *
     * @param category the category of plan requests
     * @return ApiResponse containing a list of pending requests
     */
    @GetMapping("/plan-requests/{category}")
    public ResponseEntity<ApiResponse<List<RequestDto>>> getPendingPlanRequests(@PathVariable Category category) {
        log.debug("getPendingPlanRequests called category={}", category);
        List<RequestDto> requests = doctorService.getPendingPlanRequests(category);
        if (requests == null || requests.isEmpty()) {
            log.warn("getPendingPlanRequests empty category={}", category);
        } else {
            log.info("getPendingPlanRequests success category={} count={}", category, requests.size());
        }
        ApiResponse<List<RequestDto>> response = new ApiResponse<>(true, "Pending plan requests fetched successfully!", requests);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves detailed information for a patient by ID.
     *
     * @param id the ID of the patient
     * @return ApiResponse containing patient details
     */
    @GetMapping("patient-details/{id}")
    public ResponseEntity<ApiResponse<PatientDocDto>> getPatientById(@PathVariable int id){
        log.debug("getPatientById called patientId={}", id);
        PatientDocDto patientDto = doctorService.getPatientById(id);
        log.info("getPatientById success patientId={}", id);
        ApiResponse<PatientDocDto> response = new ApiResponse<>(true,"Patient detailed fetched successfully",patientDto);
        return ResponseEntity.ok(response);
    }

    /**
     * @author Aryan Goel
     * Accepts a plan request.
     *
     * @param requestAcceptDto the request acceptance payload
     * @return ApiResponse containing the accepted request details
     */
    @PatchMapping("/plan-requests/accept")
    public ResponseEntity<ApiResponse<RequestDto>> acceptPlanRequest(@Valid @RequestBody RequestAcceptDto requestAcceptDto) {
        log.debug("acceptPlanRequest called requestId={}", requestAcceptDto.requestId());

        RequestDto acceptedRequest = doctorService.acceptPlanRequest(requestAcceptDto);
        log.info("acceptPlanRequest success requestId={}", requestAcceptDto.requestId());
        ApiResponse<RequestDto> response = new ApiResponse<>(true, "Plan request accepted successfully!", acceptedRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all wellness plans.
     *
     * @return ApiResponse containing a list of wellness plans
     */
    @GetMapping("/wellness-plans")
    public ResponseEntity<ApiResponse<List<WellnessPlanResponse>>> getAllPlan(){
        log.debug("getAllPlan called");
        List<WellnessPlanResponse> wellnessPlanResponse = doctorService.getAllPlan();
        if (wellnessPlanResponse == null || wellnessPlanResponse.isEmpty()) {
            log.warn("getAllPlan empty");
        } else {
            log.info("getAllPlan success count={}", wellnessPlanResponse.size());
        }
        ApiResponse<List<WellnessPlanResponse>> response = new ApiResponse<>(true,"Wellnessplans are fetched successfully",wellnessPlanResponse);
        return ResponseEntity.ok(response);
    }

}
