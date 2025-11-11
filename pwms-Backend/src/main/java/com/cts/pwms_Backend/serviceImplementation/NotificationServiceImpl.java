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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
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
        log.debug("createDoctorNotification called doctorId={}", doctorId);
        DoctorNotification notification = new DoctorNotification();

        notification.setDoctor(doctorDao.findById(doctorId).orElseThrow(() -> {
            log.warn("createDoctorNotification doctor not found doctorId={}", doctorId);
            return new EntityNotFoundException("Doctor not found with ID: " + doctorId);
        }));
        notification.setDescription(description);
        notification.setSeen(false);
        notification.setTimestamp(LocalDateTime.now());
        doctorNotificationDao.save(notification);
        log.info("createDoctorNotification success doctorId={} notificationId={}", doctorId, notification.getId());
    }

    @Override
    public void createPatientNotification(int patientId, String description) {
        log.debug("createPatientNotification called patientId={}", patientId);
        PatientNotification notification = new PatientNotification();

        notification.setPatient(patientDao.findById(patientId).orElseThrow(() -> {
            log.warn("createPatientNotification patient not found patientId={}", patientId);
            return new EntityNotFoundException("Patient not found with ID: " + patientId);
        }));
        notification.setDescription(description);
        notification.setSeen(false);
        notification.setTimestamp(LocalDateTime.now());
        patientNotificationDao.save(notification);
        log.info("createPatientNotification success patientId={} notificationId={}", patientId, notification.getId());
    }

    @Override
    public void markDoctorNotificationAsSeen(int notificationId) {
        log.debug("markDoctorNotificationAsSeen called notificationId={}", notificationId);
        DoctorNotification notification = doctorNotificationDao.findById(notificationId).orElseThrow(() -> {
            log.warn("markDoctorNotificationAsSeen not found notificationId={}", notificationId);
            return new EntityNotFoundException("Notification not found with ID: " + notificationId);
        });
        notification.setSeen(true);
        doctorNotificationDao.save(notification);
        log.info("markDoctorNotificationAsSeen success notificationId={}", notificationId);
    }

    @Override
    public void markPatientNotificationAsSeen(int notificationId) {
        log.debug("markPatientNotificationAsSeen called notificationId={}", notificationId);
        PatientNotification notification = patientNotificationDao.findById(notificationId).orElseThrow(() -> {
            log.warn("markPatientNotificationAsSeen not found notificationId={}", notificationId);
            return new EntityNotFoundException("Notification not found with ID: " + notificationId);
        });
        notification.setSeen(true);
        patientNotificationDao.save(notification);
        log.info("markPatientNotificationAsSeen success notificationId={}", notificationId);
    }

    @Override
    public List<NotificationDto> fetchDoctorNotifications(int doctorId) {
        log.debug("fetchDoctorNotifications called doctorId={}", doctorId);
        List<NotificationDto> doctorNotifications = doctorNotificationDao.findByDoctorIdOrderByTimestampDesc(doctorId).stream().map((notification)->{
            return NotificationDto.builder()
                    .id(notification.getId())
                    .isSeen(notification.isSeen())
                    .userId(notification.getDoctor().getId())
                    .description(notification.getDescription())
                    .timeStamp(notification.getTimestamp())
                    .build();
        }).toList();
        if (doctorNotifications.isEmpty()) {
            log.warn("fetchDoctorNotifications empty doctorId={}", doctorId);
        } else {
            log.info("fetchDoctorNotifications success doctorId={} count={}", doctorId, doctorNotifications.size());
        }
        return doctorNotifications;
    }

    @Override
    public List<NotificationDto> fetchPatientNotifications(int patientId) {
        log.debug("fetchPatientNotifications called patientId={}", patientId);
        List<NotificationDto> patientNotifications = patientNotificationDao.findByPatientIdOrderByTimestampDesc(patientId).stream().map((notification)->{
            return NotificationDto.builder()
                    .id(notification.getId())
                    .isSeen(notification.isSeen())
                    .userId(notification.getPatient().getId())
                    .description(notification.getDescription())
                    .timeStamp(notification.getTimestamp())
                    .build();
        }).toList();
        if (patientNotifications.isEmpty()) {
            log.warn("fetchPatientNotifications empty patientId={}", patientId);
        } else {
            log.info("fetchPatientNotifications success patientId={} count={}", patientId, patientNotifications.size());
        }
        return patientNotifications;
    }
}
