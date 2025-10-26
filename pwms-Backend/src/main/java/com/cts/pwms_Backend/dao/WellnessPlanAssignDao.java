package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.projection.DoctorSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WellnessPlanAssignDao extends JpaRepository<WellnessPlanAssign, Integer> {
    Optional<WellnessPlanAssign> findByPatientId(int patientId);



}
