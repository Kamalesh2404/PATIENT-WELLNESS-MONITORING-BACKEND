package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.DoctorNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorNotificationDao extends JpaRepository<DoctorNotification,Integer> {
    List<DoctorNotification> findByDoctorId(int doctorId);

    List<DoctorNotification> findByDoctorIdOrderByTimestampDesc(int doctorId);
}