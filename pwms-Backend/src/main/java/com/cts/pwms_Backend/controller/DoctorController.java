package com.cts.pwms_Backend.controller;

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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;




@RestController
@RequestMapping("/doctor")

public class DoctorController {

    @Autowired
    private DoctorServiceImpl doctorService;

    @Autowired
    private WellnessPlanServiceImpl wellnessPlanService;




    @PostMapping("/createAndAssignPlan")
    public WellnessPlanAssign createAndAssignWellnessPlan(@RequestBody CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto)  {

        return doctorService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);
    }

    @PostMapping("/assign-plan")
    public WellnessPlanAssign assignWellnessPlan(@RequestBody AssignPlanRequestDto assignPlanRequestDto) {
        return wellnessPlanService.assignWellnessPlan(assignPlanRequestDto);
    }


//
//@PostMapping("/assign-plan")
//public WellnessPlanAssign assignWellnessPlan(@RequestBody AssignPlanRequestDto assignPlanRequestDto) {
//    return wellnessPlanService.assignWellnessPlan(assignPlanRequestDto);
//}





}
