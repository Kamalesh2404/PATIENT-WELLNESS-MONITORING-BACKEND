package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.config.JwtService;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.service.PatientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    private PatientDashboardDto patientDashboardDto;
    private RequestDto requestDto;
    private PatientEditProfileRequestDto patientEditProfileRequestDto;
    private PatientDto patientDto;
    private CreateRequestDto createRequestDto;
    private DoctorDto doctorDto;
    private WellnessPlanDto wellnessPlanDto;
    private List<TrackerDTO> trackerDtoList;

    @BeforeEach
    void setUp() {
        doctorDto = DoctorDto.builder()
                .id(1)
                .fname("John")
                .lname("Doe")
                .mobile(1234567890L)
                .totalExperience(5)
                .build();

        wellnessPlanDto = WellnessPlanDto.builder()
                .id(10)
                .planName("Heart Health")
                .days(7)
                .tasks(new String[][]{{"Task 1", "Task 2"}})
                .build();

        trackerDtoList = Collections.singletonList(
                new TrackerDTO(100, "Morning Walk", 1, TaskStatus.Completed)
        );

        patientDashboardDto = new PatientDashboardDto(
                doctorDto,
                wellnessPlanDto,
                trackerDtoList
        );

        requestDto = RequestDto.builder()
                .id(1)
                .patientId(1)
                .category(Category.DERMATOLOGY)
                .isAccepted(false)
                .requestDescription("Need a new plan for skin care.")
                .build();

        patientEditProfileRequestDto = new PatientEditProfileRequestDto(
                1,
                "No allergies",
                9876543210L
        );

        patientDto = PatientDto.builder()
                .id(1)
                .fname("Jane")
                .lname("Doe")
                .age(30)
                .mobile(9876543210L)
                .medicalHistory("No allergies")
                .build();

        createRequestDto = new CreateRequestDto();
        createRequestDto.setPatientId(1);
        createRequestDto.setCategory(Category.DERMATOLOGY);
        createRequestDto.setRequestDescription("Need a new plan for skin care.");
    }

    @Test
    void testGetPatientDashboardDetails() throws Exception {
        when(patientService.getPatientDashboardDetails(anyInt())).thenReturn(patientDashboardDto);

        mockMvc.perform(get("/api/v1/patient/{id}/dashboard", 1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Data fetched successfully!"))
                .andExpect(jsonPath("$.data.assignedDoctor.fname").value("John"))
                .andExpect(jsonPath("$.data.assignedDoctor.lname").value("Doe"))
                .andExpect(jsonPath("$.data.wellnessPlan.planName").value("Heart Health"))
                .andExpect(jsonPath("$.data.todayTasks[0].taskName").value("Morning Walk"));
    }

    @Test
    void testGetUnacceptedRequests() throws Exception {
        when(patientService.getUnacceptedRequests(anyInt())).thenReturn(requestDto);

        mockMvc.perform(get("/api/v1/patient/getUnacceptedRequests/{id}", 1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Data fetched successfully!"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.patientId").value(1))
                .andExpect(jsonPath("$.data.category").value("DERMATOLOGY"))
                .andExpect(jsonPath("$.data.isAccepted").value(false));
    }

    @Test
    void testEditProfile() throws Exception {
        when(patientService.editProfile(anyInt(), anyString(), anyLong())).thenReturn(patientDto);

        mockMvc.perform(patch("/api/v1/patient/profile/edit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patientEditProfileRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Data fetched successfully!"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.fname").value("Jane"))
                .andExpect(jsonPath("$.data.mobile").value(9876543210L))
                .andExpect(jsonPath("$.data.medicalHistory").value("No allergies"));
    }

    @Test
    void testCreatePlanRequest() throws Exception {
        when(patientService.createPlanRequest(any(CreateRequestDto.class))).thenReturn(requestDto);

        mockMvc.perform(post("/api/v1/patient/request-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.message").value("Plan request created successfully!"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.category").value("DERMATOLOGY"))
                .andExpect(jsonPath("$.data.requestDescription").value("Need a new plan for skin care."));
    }
}
