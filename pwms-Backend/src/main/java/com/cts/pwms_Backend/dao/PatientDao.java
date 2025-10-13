package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientDao extends JpaRepository<Patient, Integer> {
    Patient findByMobile(String mobile);
}