package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;

public interface WellnessPlanService {
    String assignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto);
    String createWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto);
}
