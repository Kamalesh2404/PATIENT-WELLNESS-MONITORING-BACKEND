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
    private PatientDashboardDto getPatientDashboardDetails(@PathVariable int id){
        return patientService.getPatientDashboardDetails(id);
    }
    @PutMapping("/profile/edit")
    private PatientDto editProfile(@RequestBody PatientEditProfileRequestDto requestDto){
        return patientService.editProfile(requestDto.id(),requestDto.medicalHistory());
    }



    @PostMapping("/request-plan")
    public ResponseEntity<ApiResponse<RequestDto>> createPlanRequest(
            @RequestBody CreateRequestDto requestDto) {
        RequestDto newRequest = patientService.createPlanRequest(requestDto);
        ApiResponse<RequestDto> response = new ApiResponse<>(true, "Plan request created successfully!", newRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
