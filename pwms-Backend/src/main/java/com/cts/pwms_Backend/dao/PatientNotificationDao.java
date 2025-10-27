package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.PatientNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientNotificationDao extends JpaRepository<PatientNotification, Integer> {
    List<PatientNotification> findByPatientId(int patientId);

    List<PatientNotification> findByPatientIdOrderByTimestampDesc(int patientId);
}