package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.DoctorNotification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorNotificationDao extends JpaRepository<DoctorNotification,Integer> {



}