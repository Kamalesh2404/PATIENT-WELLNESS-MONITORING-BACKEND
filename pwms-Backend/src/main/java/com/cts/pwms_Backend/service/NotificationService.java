package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.NotificationDto;
import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.PatientNotification;

import java.util.List;

public interface NotificationService {

    void createDoctorNotification(int doctorId, String description);

    void createPatientNotification(int patientId, String description);

    void markDoctorNotificationAsSeen(int notificationId);

    void markPatientNotificationAsSeen(int notificationId);

    List<NotificationDto> fetchDoctorNotifications(int doctorId);

    List<NotificationDto> fetchPatientNotifications(int patientId);
}
