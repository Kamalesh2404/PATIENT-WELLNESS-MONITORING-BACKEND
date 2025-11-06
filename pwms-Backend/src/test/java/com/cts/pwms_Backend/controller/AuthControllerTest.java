package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.config.JwtAuthenticationFilter;
import com.cts.pwms_Backend.config.JwtService;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    // satisfy security-related autowiring in the test context
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @DisplayName("POST /api/v1/auth/doctor-register - success")
    void registerDoctor_success() throws Exception {
        DoctorSignUpRequestDto req = new DoctorSignUpRequestDto("John", "Doe", 5, 9876543210L, "Abcd1@3", Category.CARDIOLOGY);
        DoctorSignUpResponseDto resp = new DoctorSignUpResponseDto(1, "John", "Doe", 5, Category.CARDIOLOGY, 9876543210L);

        when(authService.registerDoctor(any(DoctorSignUpRequestDto.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/auth/doctor-register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data.doctorId").value(1));

        verify(authService, times(1)).registerDoctor(any(DoctorSignUpRequestDto.class));
        verifyNoMoreInteractions(authService);
    }

    @Test
    @DisplayName("GET /api/v1/auth/doctor-all - success returns list")
    void getAllDoctors_success() throws Exception {
        Doctor d = new Doctor();
        d.setId(1);
        d.setFname("John");
        when(authService.getAllDoctors()).thenReturn(List.of(d));

        mockMvc.perform(get("/api/v1/auth/doctor-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(authService, times(1)).getAllDoctors();
        verifyNoMoreInteractions(authService);
    }

    @Test
    @DisplayName("POST /api/v1/auth/login-doctor - success")
    void loginDoctor_success() throws Exception {
        DoctorLoginRequestDto req = new DoctorLoginRequestDto(9876543210L, "Abcd1@3");
        DoctorLoginResponseDto resp = new DoctorLoginResponseDto(9876543210L, 1, "John", "Doe", 5, Category.CARDIOLOGY, "token");

        when(authService.loginDoctor(any(DoctorLoginRequestDto.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/auth/login-doctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data.token").value("token"));

        verify(authService, times(1)).loginDoctor(any(DoctorLoginRequestDto.class));
        verifyNoMoreInteractions(authService);
    }

    @Test
    @DisplayName("POST /api/v1/auth/register-patient - success")
    void registerPatient_success() throws Exception {
        PatientSignUpRequestDto req = new PatientSignUpRequestDto("Jane", "Doe", 30, 9123456780L, "Abcd1@3", "none");
        PatientSignUpResponseDto resp = new PatientSignUpResponseDto(1, "Jane", "Doe", 30, 9123456780L, "none");

        when(authService.registerPatient(any(PatientSignUpRequestDto.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/auth/register-patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data.patientId").value(1));

        verify(authService, times(1)).registerPatient(any(PatientSignUpRequestDto.class));
        verifyNoMoreInteractions(authService);
    }

    @Test
    @DisplayName("POST /api/v1/auth/login-patient - success")
    void loginPatient_success() throws Exception {
        PatientLoginRequestDto req = new PatientLoginRequestDto(9123456780L, "Abcd1@3");
        PatientLoginResponseDto resp = new PatientLoginResponseDto(9123456780L, 1, "Jane", "Doe", 30, "none", "token");

        when(authService.loginPatient(any(PatientLoginRequestDto.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/auth/login-patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data.token").value("token"));

        verify(authService, times(1)).loginPatient(any(PatientLoginRequestDto.class));
        verifyNoMoreInteractions(authService);
    }

    @Test
    @DisplayName("GET /api/v1/auth/patient-details - success returns list")
    void getAllPatientDetails_success() throws Exception {
        Patient p = new Patient();
        p.setId(1);
        p.setFname("Jane");
        when(authService.getAllPatientDetails()).thenReturn(List.of(p));

        mockMvc.perform(get("/api/v1/auth/patient-details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(authService, times(1)).getAllPatientDetails();
        verifyNoMoreInteractions(authService);
    }

    @Test
    @DisplayName("PATCH /api/v1/auth/changepassword - success returns plain string")
    void changePassword_success() throws Exception {
        ChangePasswordRequestDto req = new ChangePasswordRequestDto(6666666666L, true, "NewPwd1!");

        when(authService.changePassword(any(ChangePasswordRequestDto.class))).thenReturn("Password changed successfully");

        mockMvc.perform(patch("/api/v1/auth/changepassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("Password changed successfully"));

        verify(authService, times(1)).changePassword(any(ChangePasswordRequestDto.class));
        verifyNoMoreInteractions(authService);
    }
}
