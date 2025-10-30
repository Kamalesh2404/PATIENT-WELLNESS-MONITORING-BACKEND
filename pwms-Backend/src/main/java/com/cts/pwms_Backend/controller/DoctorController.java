package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.ApiResponse;

import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.service.DoctorService;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.RequiredArgsConstructor;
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


@RestController
@RequestMapping("/api/v1/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping("/adherence/{patientId}")
    public ResponseEntity<PatientAdherenceResponseDto> overallAdherenceCalculator(@PathVariable int patientId) {
        PatientAdherenceResponseDto response = doctorService.calculateAdherence(patientId);
        return ResponseEntity.ok(response);
    }



@PostMapping("/createAndAssignPlan")
public ResponseEntity<ApiResponse<CreateAndAssignWellnessPlanResponseDto>> createAndAssignWellnessPlan(@RequestBody CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) {


    CreateAndAssignWellnessPlanResponseDto responseDto = doctorService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);


    ApiResponse<CreateAndAssignWellnessPlanResponseDto> response =
            new ApiResponse<>(true, "createAndAssignPlan Successfully", responseDto);

    return ResponseEntity.ok(response);
}




    public ResponseEntity<ApiResponse<WellnessPlanAssign>> createAndAssignWellnessPlan(@RequestBody CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) {

        WellnessPlanAssign wellnessPlanAssign = doctorService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);

        ApiResponse<WellnessPlanAssign> response = new ApiResponse<>(true, "createAndAssignPlan Successfully", wellnessPlanAssign);



    @PutMapping("{id}/edit-profile")
    private ResponseEntity<ApiResponse<DoctorSignUpResponseDto>> editProfile(@PathVariable int id, @RequestBody DoctorEditProfileRequestDto doctorEditProfileRequestDto) {
        DoctorSignUpResponseDto doctorSignUpResponseDto = doctorService.editProfile(id, doctorEditProfileRequestDto.mobile());
        ApiResponse<DoctorSignUpResponseDto> response = new ApiResponse<>(true, "Profile Edited", doctorSignUpResponseDto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/assign-plan")
    public ResponseEntity<ApiResponse<AssignPlanResponseDto>> assignWellnessPlan(@RequestBody AssignPlanRequestDto assignPlanRequestDto) {

        AssignPlanResponseDto assignPlanResponseDto = doctorService.assignWellnessPlan(assignPlanRequestDto);

        ApiResponse<AssignPlanResponseDto> response = new ApiResponse<>(
                true,
                "Wellness Plan Assigned Successfully",
                assignPlanResponseDto
        );

        return ResponseEntity.ok(response);


    }

    @Autowired
    private WellnessPlanServiceImpl wellnessPlanService;


    @GetMapping("/dashboard/{doctorId}")
    public ResponseEntity<DoctorDashboardResponseDto> getDashboard(@PathVariable int doctorId) {
        DoctorDashboardResponseDto dashboard = doctorService.getDoctorDashboardData(doctorId);
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/plan-requests/{category}")
    public ResponseEntity<ApiResponse<List<RequestDto>>> getPendingPlanRequests(@PathVariable Category category) {
        List<RequestDto> requests = doctorService.getPendingPlanRequests(category);
        ApiResponse<List<RequestDto>> response = new ApiResponse<>(true, "Pending plan requests fetched successfully!", requests);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/plan-requests/accept")
    public ResponseEntity<ApiResponse<RequestDto>> acceptPlanRequest(@RequestBody RequestAcceptDto requestAcceptDto) {

        RequestDto acceptedRequest = doctorService.acceptPlanRequest(requestAcceptDto);
        ApiResponse<RequestDto> response = new ApiResponse<>(true, "Plan request accepted successfully!", acceptedRequest);

        return ResponseEntity.ok(response);
    }


}
