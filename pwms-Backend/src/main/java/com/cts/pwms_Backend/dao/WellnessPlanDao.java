package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.WellnessPlan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WellnessPlanDao extends JpaRepository<WellnessPlan, Integer> {

}