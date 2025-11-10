package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.config.JwtService;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.service.DoctorService;
import com.cts.pwms_Backend.serviceImplementation.WellnessPlanServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DoctorController.class)
@AutoConfigureMockMvc(addFilters = false)
public class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private JwtService jwtService; // Mocked to avoid issues with security context loading

    @MockitoBean // <-- ADD THIS LINE
    private WellnessPlanServiceImpl wellnessPlanService;

    @Autowired
    private ObjectMapper objectMapper;

    private PatientAdherenceResponseDto patientAdherenceResponseDto;
    private CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto;
    private CreateAndAssignWellnessPlanResponseDto createAndAssignWellnessPlanResponseDto;
    private DoctorEditProfileRequestDto doctorEditProfileRequestDto;
    private DoctorSignUpResponseDto doctorSignUpResponseDto;
    private AssignPlanRequestDto assignPlanRequestDto;
    private AssignPlanResponseDto assignPlanResponseDto;
    private DoctorDashboardResponseDto doctorDashboardResponseDto;
    private RequestDto requestDto;
    private RequestAcceptDto requestAcceptDto;
    private PatientDocDto patientDocDto;
    private WellnessPlanResponse wellnessPlanResponse;

    @BeforeEach
    void setUp() {
        patientAdherenceResponseDto = PatientAdherenceResponseDto.builder()
                .adherencePercent(80.0f)
                .numberOfDaysCompleted(8)
                .totalNumberOfDays(10)
                .build();

        createAndAssignWellnessPlanRequestDto = new CreateAndAssignWellnessPlanRequestDto("Test Plan", 10, new String[][]{{"Task1"}}, 1);
        createAndAssignWellnessPlanResponseDto = new CreateAndAssignWellnessPlanResponseDto(10);

        doctorEditProfileRequestDto = new DoctorEditProfileRequestDto(9876543210L);
        doctorSignUpResponseDto = DoctorSignUpResponseDto.builder()
                .doctorId(1)
                .fname("John")
                .lname("Doe")
                .mobile(9876543210L)
                .department(Category.CARDIOLOGY)
                .totalExperience(5)
                .build();

        assignPlanRequestDto = new AssignPlanRequestDto(1, 1);
        assignPlanResponseDto = new AssignPlanResponseDto("Test Plan", 10);

        doctorDashboardResponseDto = DoctorDashboardResponseDto.builder()
                .assignedPatients(Collections.emptyList())
                .unassignedPatients(Collections.emptyList())
                .build();

        requestDto = RequestDto.builder()
                .id(1)
                .patientId(1)
                .category(Category.CARDIOLOGY)
                .isAccepted(true)
                .requestDescription("Need a plan")
                .build();

        requestAcceptDto = new RequestAcceptDto(1, 1);

        patientDocDto = new PatientDocDto(PatientDto.builder().id(1).fname("Test").build(), LocalDate.now());

        wellnessPlanResponse = WellnessPlanResponse.builder().id(1).name("Wellness Plan").days(30).build();
    }

    @Test
    void testOverallAdherenceCalculator() throws Exception {
        when(doctorService.calculateAdherence(1)).thenReturn(patientAdherenceResponseDto);

        mockMvc.perform(get("/api/v1/doctor/adherence/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Data fetched successfully"))
                .andExpect(jsonPath("$.data.adherencePercent").value(80.0));
    }

    @Test
    void testCreateAndAssignWellnessPlan() throws Exception {
        when(doctorService.createAndAssignWellnessPlan(any(CreateAndAssignWellnessPlanRequestDto.class)))
                .thenReturn(createAndAssignWellnessPlanResponseDto);

        mockMvc.perform(post("/api/v1/doctor/createAndAssignPlan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createAndAssignWellnessPlanRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("createAndAssignPlan Successfully"))
                .andExpect(jsonPath("$.data.days").value(10));
    }

    @Test
    void testEditProfile() throws Exception {
        when(doctorService.editProfile(anyInt(), any(Long.class))).thenReturn(doctorSignUpResponseDto);

        mockMvc.perform(patch("/api/v1/doctor/1/edit-profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doctorEditProfileRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Profile Edited"))
                .andExpect(jsonPath("$.data.mobile").value(9876543210L));
    }

    @Test
    void testAssignWellnessPlan() throws Exception {
        when(doctorService.assignWellnessPlan(any(AssignPlanRequestDto.class))).thenReturn(assignPlanResponseDto);

        mockMvc.perform(post("/api/v1/doctor/assign-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assignPlanRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Wellness Plan Assigned Successfully"))
                .andExpect(jsonPath("$.data.planName").value("Test Plan"));
    }

    @Test
    void testGetDashboard() throws Exception {
        when(doctorService.getDoctorDashboardData(1)).thenReturn(doctorDashboardResponseDto);

        mockMvc.perform(get("/api/v1/doctor/dashboard/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Data fetched successfully"));
    }

    @Test
    void testGetPendingPlanRequests() throws Exception {
        when(doctorService.getPendingPlanRequests(Category.CARDIOLOGY)).thenReturn(Collections.singletonList(requestDto));

        mockMvc.perform(get("/api/v1/doctor/plan-requests/{category}", Category.CARDIOLOGY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Pending plan requests fetched successfully!"))
                .andExpect(jsonPath("$.data[0].id").value(1));
    }

    @Test
    void testGetPatientById() throws Exception {
        when(doctorService.getPatientById(1)).thenReturn(patientDocDto);

        mockMvc.perform(get("/api/v1/doctor/patient-details/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Patient detailed fetched successfully"))
                .andExpect(jsonPath("$.data.patient.id").value(1));
    }

    @Test
    void testAcceptPlanRequest() throws Exception {
        when(doctorService.acceptPlanRequest(any(RequestAcceptDto.class))).thenReturn(requestDto);

        mockMvc.perform(patch("/api/v1/doctor/plan-requests/accept")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestAcceptDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Plan request accepted successfully!"))
                .andExpect(jsonPath("$.data.isAccepted").value(true));
    }

    @Test
    void testGetAllPlan() throws Exception {
        List<WellnessPlanResponse> plans = Collections.singletonList(wellnessPlanResponse);
        when(doctorService.getAllPlan()).thenReturn(plans);

        mockMvc.perform(get("/api/v1/doctor/wellness-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Wellnessplans are fetched successfully"))
                .andExpect(jsonPath("$.data[0].name").value("Wellness Plan"));
    }
}
