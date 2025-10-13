package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.WellnessPlanDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WellnessPlanDayDao extends JpaRepository<WellnessPlanDay, Integer> {
    List<WellnessPlanDay> findByWellnessPlanId(String wellnessPlanId);
}
