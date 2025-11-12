package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.model.Request;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RequestDao extends JpaRepository<Request, Integer> {
    List<Request> findByPatientId(int patientId);

    List<Request> findByPatientIdAndIsAcceptedFalse(int patientId);

    List<Request> findByCategoryAndIsAcceptedFalse(Category category);

    Optional<Request> findByIdAndIsAcceptedFalse(int id);
}