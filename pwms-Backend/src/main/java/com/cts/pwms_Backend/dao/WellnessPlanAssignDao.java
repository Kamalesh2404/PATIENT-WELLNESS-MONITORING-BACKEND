package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.WellnessPlanAssign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WellnessPlanAssignDao extends JpaRepository<WellnessPlanAssign, Integer> {
    List<WellnessPlanAssign> findByPatientId(String patientId);
}
