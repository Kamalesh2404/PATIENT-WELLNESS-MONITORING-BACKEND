package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.ApiResponse;
import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.PatientNotification;
import com.cts.pwms_Backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/doctor/{doctorId}")
    public ResponseEntity<Void> createDoctorNotification(@PathVariable int doctorId, @RequestBody String description) {
        notificationService.createDoctorNotification(doctorId, description);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/patient/{patientId}")
    public ResponseEntity<Void> createPatientNotification(@PathVariable int patientId, @RequestBody String description) {
        notificationService.createPatientNotification(patientId, description);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/doctor/seen/{notificationId}")
    public ResponseEntity<Void> markDoctorNotificationAsSeen(@PathVariable int notificationId) {
        notificationService.markDoctorNotificationAsSeen(notificationId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/patient/seen/{notificationId}")
    public ResponseEntity<Void> markPatientNotificationAsSeen(@PathVariable int notificationId) {
        notificationService.markPatientNotificationAsSeen(notificationId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<DoctorNotification>> fetchDoctorNotifications(@PathVariable int doctorId) {
        return ResponseEntity.ok(notificationService.fetchDoctorNotifications(doctorId));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<PatientNotification>> fetchPatientNotifications(@PathVariable int patientId) {
        return ResponseEntity.ok(notificationService.fetchPatientNotifications(patientId));
    }
}
