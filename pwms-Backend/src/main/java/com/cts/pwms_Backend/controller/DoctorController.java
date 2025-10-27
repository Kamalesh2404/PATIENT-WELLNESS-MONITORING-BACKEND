package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.ApiResponse;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.AssignPlanResponseDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.WellnessPlan;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.service.WellnessPlanService;
import com.cts.pwms_Backend.serviceImplementation.DoctorServiceImpl;
import com.cts.pwms_Backend.serviceImplementation.WellnessPlanServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/doctor")

public class DoctorController {

    @Autowired
    private DoctorServiceImpl doctorService;

    @Autowired
    private WellnessPlanServiceImpl wellnessPlanService;





    @PostMapping("/createAndAssignPlan")
    public ResponseEntity<ApiResponse<WellnessPlanAssign>> createAndAssignWellnessPlan(@RequestBody CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto)  {

        WellnessPlanAssign wellnessPlanAssign=doctorService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);

        ApiResponse<WellnessPlanAssign> response=new ApiResponse<>(true,"createAndAssignPlan Successfully",wellnessPlanAssign);



        return ResponseEntity.ok(response);
    }

    @PostMapping("/assign-plan")
    public ResponseEntity<ApiResponse<WellnessPlanAssign>> assignWellnessPlan(@RequestBody AssignPlanRequestDto assignPlanRequestDto) {

        WellnessPlanAssign wellnessPlanAssign = doctorService.assignWellnessPlan(assignPlanRequestDto);

        ApiResponse<WellnessPlanAssign> response = new ApiResponse<>(
                true,
                "Wellness Plan Assigned Successfully",
                wellnessPlanAssign
        );

        return ResponseEntity.ok(response);



    }













}
