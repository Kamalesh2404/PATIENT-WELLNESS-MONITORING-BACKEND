package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.service.PatientService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @GetMapping("{id}/dashboard")
    private ResponseEntity<ApiResponse<PatientDashboardDto>> getPatientDashboardDetails(@PathVariable int id){
        PatientDashboardDto patientData = patientService.getPatientDashboardDetails(id);
        ApiResponse<PatientDashboardDto> response = new ApiResponse<>(true, "Data fetched successfully!", patientData);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/getUnacceptedRequests/{id}")
    private ResponseEntity<ApiResponse<RequestDto>> getUnacceptedRequests(@PathVariable int id){
        RequestDto patientData = patientService.getUnacceptedRequests(id);
        ApiResponse<RequestDto> response = new ApiResponse<>(true, "Data fetched successfully!", patientData);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/profile/edit")
    private ResponseEntity<ApiResponse<PatientDto>> editProfile(@RequestBody PatientEditProfileRequestDto requestDto){
        PatientDto patientData = patientService.editProfile(requestDto.id(),requestDto.medicalHistory(), requestDto.mobile());
        ApiResponse<PatientDto> response = new ApiResponse<>(true, "Data fetched successfully!", patientData);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }



    @PostMapping("/request-plan")
    public ResponseEntity<ApiResponse<RequestDto>> createPlanRequest(
            @RequestBody CreateRequestDto requestDto) {
        RequestDto newRequest = patientService.createPlanRequest(requestDto);
        ApiResponse<RequestDto> response = new ApiResponse<>(true, "Plan request created successfully!", newRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
