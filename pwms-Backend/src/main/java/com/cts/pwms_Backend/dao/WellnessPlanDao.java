package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.WellnessPlan;
import com.cts.pwms_Backend.model.WellnessPlanTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WellnessPlanDao extends JpaRepository<WellnessPlan, Integer> {
 boolean existsByPlanNameIgnoringCase(String planName);
}