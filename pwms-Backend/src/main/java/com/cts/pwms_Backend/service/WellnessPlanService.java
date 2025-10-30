package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.dto.WellnessPlanDto;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.WellnessPlan;
import com.cts.pwms_Backend.model.WellnessPlanAssign;

public interface WellnessPlanService {
    WellnessPlanAssign assignWellnessPlan(WellnessPlan wellnessPlanToAssign, Patient patient);
    WellnessPlan createWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto);
    WellnessPlanDto get2DArrayWellnessPlanById(int wellnessPlanId);
    String[][] get2DArrayTaskStatusById(int assignId);
}
