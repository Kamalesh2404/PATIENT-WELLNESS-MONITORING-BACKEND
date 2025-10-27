package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.serviceImplementation.WellnessPlanServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping("/adherence/{patientId}")
    public ResponseEntity<PatientAdherenceResponseDto> overallAdherenceCalculator(@PathVariable int patientId) {
        PatientAdherenceResponseDto response = doctorService.calculateAdherence(patientId);
        return ResponseEntity.ok(response);
    }

//    @Autowired
//    private DoctorServiceImpl doctorService;


    @PostMapping("/createAndAssignPlan")
    public WellnessPlanAssign createAndAssignWellnessPlan(@RequestBody CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) throws Exception {

        return doctorService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);
    }

    @PostMapping("/assign-plan")
    public WellnessPlanAssign assignWellnessPlan(@RequestBody AssignPlanRequestDto assignPlanRequestDto) {
        return doctorService.assignWellnessPlan(assignPlanRequestDto);
    }

    @Autowired
    private WellnessPlanServiceImpl wellnessPlanService;

//    @PostMapping("/createAndAssignPlan")
//    public WellnessPlanAssign createAndAssignWellnessPlan(@RequestBody CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto)  {
//
//        return doctorService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);
//    }
//
//    @PostMapping("/assign-plan")
//    public WellnessPlanAssign assignWellnessPlan(@RequestBody AssignPlanRequestDto assignPlanRequestDto) {
//        return wellnessPlanService.assignWellnessPlan(assignPlanRequestDto);
//    }

    @GetMapping("/dashboard/{doctorId}")
    public ResponseEntity<DoctorDashboardResponseDto> getDashboard(@PathVariable int doctorId) {
        DoctorDashboardResponseDto dashboard = doctorService.getDoctorDashboardData(doctorId);
        return ResponseEntity.ok(dashboard);
    }

}
