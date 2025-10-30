package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.DoctorNotificationDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dao.PatientNotificationDao;
import com.cts.pwms_Backend.dto.NotificationDto;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.PatientNotification;
import com.cts.pwms_Backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private DoctorNotificationDao doctorNotificationDao;

    @Autowired
    private PatientNotificationDao patientNotificationDao;

    @Autowired
    private DoctorDao doctorDao;

    @Autowired
    private PatientDao patientDao;

    @Override
    public void createDoctorNotification(int doctorId, String description) {
        DoctorNotification notification = new DoctorNotification();
        notification.setDoctor(doctorDao.findById(doctorId).orElseThrow());
        notification.setDescription(description);
        notification.setSeen(false);
        notification.setTimestamp(LocalDateTime.now());
        doctorNotificationDao.save(notification);
    }

    @Override
    public void createPatientNotification(int patientId, String description) {
        PatientNotification notification = new PatientNotification();
        notification.setPatient(patientDao.findById(patientId).orElseThrow());
        notification.setDescription(description);
        notification.setSeen(false);
        notification.setTimestamp(LocalDateTime.now());
        patientNotificationDao.save(notification);
    }

    @Override
    public void markDoctorNotificationAsSeen(int notificationId) {
        DoctorNotification notification = doctorNotificationDao.findById(notificationId).orElseThrow(
                () -> new EntityNotFoundException("Notification not found with ID: " + notificationId)
        );
        notification.setSeen(true);
        doctorNotificationDao.save(notification);
    }

    @Override
    public void markPatientNotificationAsSeen(int notificationId) {
        PatientNotification notification = patientNotificationDao.findById(notificationId).orElseThrow(
                () -> new EntityNotFoundException("Notification not found with ID: " + notificationId)
        );
        notification.setSeen(true);
        patientNotificationDao.save(notification);
    }

    @Override
    public List<NotificationDto> fetchDoctorNotifications(int doctorId) {
        List<NotificationDto> doctorNotifications = doctorNotificationDao.findByDoctorIdOrderByTimestampDesc(doctorId).stream().map((notification)->{
            return NotificationDto.builder()
                    .id(notification.getId())
                    .isSeen(notification.isSeen())
                    .userId(notification.getDoctor().getId())
                    .description(notification.getDescription())
                    .timeStamp(notification.getTimestamp())
                    .build();
        }).toList();

        return doctorNotifications;
    }

    @Override
    public List<NotificationDto> fetchPatientNotifications(int patientId) {
        List<NotificationDto> patientNotifications = patientNotificationDao.findByPatientIdOrderByTimestampDesc(patientId).stream().map((notification)->{
            return NotificationDto.builder()
                    .id(notification.getId())
                    .isSeen(notification.isSeen())
                    .userId(notification.getPatient().getId())
                    .description(notification.getDescription())
                    .timeStamp(notification.getTimestamp())
                    .build();
        }).toList();

        return patientNotifications;
    }
}
