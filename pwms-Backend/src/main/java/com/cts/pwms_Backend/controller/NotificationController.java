package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.ApiResponse;
import com.cts.pwms_Backend.dto.NotificationDto;
import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.PatientNotification;
import com.cts.pwms_Backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

//    @PostMapping("/doctor/{doctorId}")
//    public ResponseEntity<Void> createDoctorNotification(@PathVariable int doctorId, @RequestBody String description) {
//        notificationService.createDoctorNotification(doctorId, description);
//        return ResponseEntity.ok().build();
//    }
//
//    @PostMapping("/patient/{patientId}")
//    public ResponseEntity<Void> createPatientNotification(@PathVariable int patientId, @RequestBody String description) {
//        notificationService.createPatientNotification(patientId, description);
//        return ResponseEntity.ok().build();
//    }

    @PatchMapping("/doctor/seen/{notificationId}")
    public ResponseEntity<ApiResponse<String>> markDoctorNotificationAsSeen(@PathVariable int notificationId) {
        notificationService.markDoctorNotificationAsSeen(notificationId);
        ApiResponse<String> response = new ApiResponse<>(
                true,
                "Notification marked as seen with ID: " + notificationId,
                "Success"
        );
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/patient/seen/{notificationId}")
    public ResponseEntity<ApiResponse<String>> markPatientNotificationAsSeen(@PathVariable int notificationId) {
        notificationService.markPatientNotificationAsSeen(notificationId);
        ApiResponse<String> response = new ApiResponse<>(
                true,
                "Notification marked as seen with ID: " + notificationId,
                "Success"
        );
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> fetchDoctorNotifications(@PathVariable int doctorId) {
        List<NotificationDto> notificationDtos = notificationService.fetchDoctorNotifications(doctorId);
        ApiResponse<List<NotificationDto>> response = new ApiResponse<>(true,"Notifications fetched successfully", notificationDtos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> fetchPatientNotifications(@PathVariable int patientId) {
        List<NotificationDto> notificationDtos = notificationService.fetchPatientNotifications(patientId);
        ApiResponse<List<NotificationDto>> response = new ApiResponse<>(true,"Notifications fetched successfully", notificationDtos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
