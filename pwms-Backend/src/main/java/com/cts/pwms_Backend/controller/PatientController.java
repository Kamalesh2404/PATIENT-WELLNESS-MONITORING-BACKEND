package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.PatientDashboardDto;
import com.cts.pwms_Backend.dto.PatientDto;
import com.cts.pwms_Backend.dto.PatientEditProfileRequestDto;
import com.cts.pwms_Backend.dto.PatientSignUpResponseDto;
import com.cts.pwms_Backend.service.PatientService;
import com.cts.pwms_Backend.serviceImplementation.PatientServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/patient")
public class PatientController {

    @Autowired
    private PatientServiceImpl patientService;

    @GetMapping("{id}/dashboard")
    private PatientDashboardDto getPatientDashboardDetails(@PathVariable int id){
        return patientService.getPatientDashboardDetails(id);
    }
    @PutMapping("/profile/edit")
    private PatientDto editProfile(@RequestBody PatientEditProfileRequestDto requestDto){
        return patientService.editProfile(requestDto.id(),requestDto.medicalHistory());

    }
}
