package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.Request;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestDao extends JpaRepository<Request, Integer> {
    List<Request> findByPatientId(String patientId);
}