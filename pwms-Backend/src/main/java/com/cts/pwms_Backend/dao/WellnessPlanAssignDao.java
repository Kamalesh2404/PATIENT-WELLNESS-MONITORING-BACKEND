package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.WellnessPlanAssign;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WellnessPlanAssignDao extends JpaRepository<WellnessPlanAssign, Integer> {
    List<WellnessPlanAssign> findByPatientId(int patientId);
}
