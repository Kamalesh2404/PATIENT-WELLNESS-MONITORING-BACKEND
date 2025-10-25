package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.WellnessPlan;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.service.WellnessPlanService;
import com.cts.pwms_Backend.serviceImplementation.DoctorServiceImpl;
import com.cts.pwms_Backend.serviceImplementation.WellnessPlanServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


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

    @PutMapping("profile/edit")
    public DoctorSignUpResponseDto editProfile(@RequestBody DoctorEditProfileRequestDto editProfileRequestDto){
        return doctorService.editProfile(editProfileRequestDto.id(),editProfileRequestDto.mobile());
    }


//
//@PostMapping("/assign-plan")
//public WellnessPlanAssign assignWellnessPlan(@RequestBody AssignPlanRequestDto assignPlanRequestDto) {
//    return wellnessPlanService.assignWellnessPlan(assignPlanRequestDto);
//}





}
