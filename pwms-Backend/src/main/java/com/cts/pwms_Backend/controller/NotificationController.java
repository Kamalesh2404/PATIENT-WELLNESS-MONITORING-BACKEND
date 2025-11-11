package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.ApiResponse;
import com.cts.pwms_Backend.dto.NotificationDto;
import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.PatientNotification;
import com.cts.pwms_Backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for notification-related endpoints for doctors and patients.
 * <p>
 * Handles API requests for marking notifications as seen and fetching notifications for users.
 * </p>
 *
 *
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notifications")
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Marks a doctor notification as seen.
     *
     * @param notificationId the ID of the notification
     * @return ApiResponse indicating the result of the operation
     */
    @PatchMapping("/doctor/seen/{notificationId}")
    public ResponseEntity<ApiResponse<String>> markDoctorNotificationAsSeen(@PathVariable int notificationId) {
        log.debug("markDoctorNotificationAsSeen called notificationId={}", notificationId);
        notificationService.markDoctorNotificationAsSeen(notificationId);
        log.info("markDoctorNotificationAsSeen success notificationId={}", notificationId);
        ApiResponse<String> response = new ApiResponse<>(
                true,
                "Notification marked as seen with ID: " + notificationId,
                "Success"
        );
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Marks a patient notification as seen.
     *
     * @param notificationId the ID of the notification
     * @return ApiResponse indicating the result of the operation
     */
    @PatchMapping("/patient/seen/{notificationId}")
    public ResponseEntity<ApiResponse<String>> markPatientNotificationAsSeen(@PathVariable int notificationId) {
        log.debug("markPatientNotificationAsSeen called notificationId={}", notificationId);
        notificationService.markPatientNotificationAsSeen(notificationId);
        log.info("markPatientNotificationAsSeen success notificationId={}", notificationId);
        ApiResponse<String> response = new ApiResponse<>(
                true,
                "Notification marked as seen with ID: " + notificationId,
                "Success"
        );
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Fetches all notifications for a doctor.
     *
     * @param doctorId the ID of the doctor
     * @return ApiResponse containing a list of notifications
     */
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> fetchDoctorNotifications(@PathVariable int doctorId) {
        log.debug("fetchDoctorNotifications called doctorId={}", doctorId);
        List<NotificationDto> notificationDtos = notificationService.fetchDoctorNotifications(doctorId);
        if (notificationDtos == null || notificationDtos.isEmpty()) {
            log.warn("fetchDoctorNotifications empty doctorId={}", doctorId);
        } else {
            log.info("fetchDoctorNotifications success doctorId={} count={}", doctorId, notificationDtos.size());
        }
        ApiResponse<List<NotificationDto>> response = new ApiResponse<>(true,"Notifications fetched successfully", notificationDtos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Fetches all notifications for a patient.
     *
     * @param patientId the ID of the patient
     * @return ApiResponse containing a list of notifications
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> fetchPatientNotifications(@PathVariable int patientId) {
        log.debug("fetchPatientNotifications called patientId={}", patientId);
        List<NotificationDto> notificationDtos = notificationService.fetchPatientNotifications(patientId);
        if (notificationDtos == null || notificationDtos.isEmpty()) {
            log.warn("fetchPatientNotifications empty patientId={}", patientId);
        } else {
            log.info("fetchPatientNotifications success patientId={} count={}", patientId, notificationDtos.size());
        }
        ApiResponse<List<NotificationDto>> response = new ApiResponse<>(true,"Notifications fetched successfully", notificationDtos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
