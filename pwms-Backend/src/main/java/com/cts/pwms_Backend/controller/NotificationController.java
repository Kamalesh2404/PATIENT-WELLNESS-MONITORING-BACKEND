package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.PatientNotification;
import com.cts.pwms_Backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/notifications/doctor/{doctorId}")
    public ResponseEntity<Void> createDoctorNotification(@PathVariable int doctorId, @RequestBody String description) {
        notificationService.createDoctorNotification(doctorId, description);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/notifications/patient/{patientId}")
    public ResponseEntity<Void> createPatientNotification(@PathVariable int patientId, @RequestBody String description) {
        notificationService.createPatientNotification(patientId, description);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/notifications/doctor/seen/{notificationId}")
    public ResponseEntity<Void> markDoctorNotificationAsSeen(@PathVariable int notificationId) {
        notificationService.markDoctorNotificationAsSeen(notificationId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/notifications/patient/seen/{notificationId}")
    public ResponseEntity<Void> markPatientNotificationAsSeen(@PathVariable int notificationId) {
        notificationService.markPatientNotificationAsSeen(notificationId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/notifications/doctor/{doctorId}")
    public ResponseEntity<List<DoctorNotification>> fetchDoctorNotifications(@PathVariable int doctorId) {
        return ResponseEntity.ok(notificationService.fetchDoctorNotifications(doctorId));
    }

    @GetMapping("/notifications/patient/{patientId}")
    public ResponseEntity<List<PatientNotification>> fetchPatientNotifications(@PathVariable int patientId) {
        return ResponseEntity.ok(notificationService.fetchPatientNotifications(patientId));
    }
}
