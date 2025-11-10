package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.config.JwtAuthenticationFilter;
import com.cts.pwms_Backend.config.JwtService;
import com.cts.pwms_Backend.dto.NotificationDto;
import com.cts.pwms_Backend.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void markDoctorNotificationAsSeen_returnsOk_and_callsService() throws Exception {
        int notificationId = 1;
        doNothing().when(notificationService).markDoctorNotificationAsSeen(notificationId);

        mockMvc.perform(patch("/api/v1/notifications/doctor/seen/{notificationId}", notificationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Notification marked as seen with ID: " + notificationId))
                .andExpect(jsonPath("$.data").value("Success"));

        verify(notificationService, times(1)).markDoctorNotificationAsSeen(notificationId);
    }

    @Test
    void markPatientNotificationAsSeen_returnsOk_and_callsService() throws Exception {
        int notificationId = 2;
        doNothing().when(notificationService).markPatientNotificationAsSeen(notificationId);

        mockMvc.perform(patch("/api/v1/notifications/patient/seen/{notificationId}", notificationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Notification marked as seen with ID: " + notificationId))
                .andExpect(jsonPath("$.data").value("Success"));

        verify(notificationService, times(1)).markPatientNotificationAsSeen(notificationId);
    }

    @Test
    void fetchDoctorNotifications_returnsList() throws Exception {
        int doctorId = 3;
        LocalDateTime now = LocalDateTime.now();
        List<NotificationDto> dtos = List.of(
                NotificationDto.builder().id(1).userId(doctorId).description("Doctor Note 1").isSeen(false).timeStamp(now).build(),
                NotificationDto.builder().id(2).userId(doctorId).description("Doctor Note 2").isSeen(true).timeStamp(now).build()
        );
        when(notificationService.fetchDoctorNotifications(doctorId)).thenReturn(dtos);

        mockMvc.perform(get("/api/v1/notifications/doctor/{doctorId}", doctorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Notifications fetched successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].userId").value(doctorId))
                .andExpect(jsonPath("$.data[0].description").value("Doctor Note 1"))
                .andExpect(jsonPath("$.data[0].isSeen").value(false))
                .andExpect(jsonPath("$.data[1].id").value(2))
                .andExpect(jsonPath("$.data[1].isSeen").value(true));
    }

    @Test
    void fetchPatientNotifications_returnsList() throws Exception {
        int patientId = 4;
        LocalDateTime now = LocalDateTime.now();
        List<NotificationDto> dtos = List.of(
                NotificationDto.builder().id(10).userId(patientId).description("Patient Note").isSeen(false).timeStamp(now).build()
        );
        when(notificationService.fetchPatientNotifications(patientId)).thenReturn(dtos);

        mockMvc.perform(get("/api/v1/notifications/patient/{patientId}", patientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Notifications fetched successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(10))
                .andExpect(jsonPath("$.data[0].userId").value(patientId))
                .andExpect(jsonPath("$.data[0].description").value("Patient Note"))
                .andExpect(jsonPath("$.data[0].isSeen").value(false));
    }
}
