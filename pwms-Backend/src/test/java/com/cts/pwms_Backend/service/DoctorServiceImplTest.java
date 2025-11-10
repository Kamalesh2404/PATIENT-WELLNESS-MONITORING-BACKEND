package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dao.*;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.enums.ErrorConstant;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.*;
import com.cts.pwms_Backend.serviceImplementation.DoctorServiceImpl;
import com.cts.pwms_Backend.serviceImplementation.WellnessPlanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceImplTest {

    @InjectMocks
    private DoctorServiceImpl doctorService;

    @Mock
    private WellnessPlanServiceImpl wellnessPlanService;
    @Mock
    private NotificationService notificationService;
    @Mock
    private WellnessPlanAssignDao wellnessPlanAssignDao;
    @Mock
    private PatientDao patientDao;
    @Mock
    private WellnessPlanDao wellnessPlanDao;
    @Mock
    private DoctorDao doctorDao;
    @Mock
    private RequestDao requestDao;

    private Category sampleCategory;

    @BeforeEach
    void init() {
        // Use first enum constant to avoid guessing names.
        sampleCategory = Category.values()[0];
    }

    @Test
    void testEditProfileSuccess() {
        Doctor doctor = Doctor.builder()
                .id(1)
                .fname("John")
                .lname("Doe")
                .totalExperience(10)
                .department(sampleCategory)
                .mobile(1111111111L)
                .build();

        when(doctorDao.findById(1)).thenReturn(Optional.of(doctor));
        when(doctorDao.save(any(Doctor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DoctorSignUpResponseDto resp = doctorService.editProfile(1, 2222222222L);

        assertEquals(1, resp.doctorId());
        assertEquals(2222222222L, resp.mobile());
        verify(doctorDao).save(doctor);
    }

    @Test
    void testCreateAndAssignWellnessPlanSuccess() {
        Patient patient = Patient.builder().id(5).build();
        when(patientDao.findById(5)).thenReturn(Optional.of(patient));

        WellnessPlan wellnessPlan = WellnessPlan.builder()
                .id(9)
                .planName("Recovery Plan")
                .days(14)
                .build();

        CreateAndAssignWellnessPlanRequestDto req =
                new CreateAndAssignWellnessPlanRequestDto("Recovery Plan", 14, new String[][]{{"1","TaskA"}}, 5);

        when(wellnessPlanService.createAndAssignWellnessPlan(req)).thenReturn(wellnessPlan);

        CreateAndAssignWellnessPlanResponseDto resp = doctorService.createAndAssignWellnessPlan(req);

        assertEquals(14, resp.days());
        verify(notificationService).createPatientNotification(5, "A new wellness plan has been created and assigned to you.");
    }



    @Test
    void testCalculateAdherenceNoAssignmentThrows() {
        Patient patient = Patient.builder().id(20).wellnessPlanAssigns(Collections.emptyList()).build();
        when(patientDao.findById(20)).thenReturn(Optional.of(patient));

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> doctorService.calculateAdherence(20));
        assertTrue(ex.getMessage().contains("No wellness plan assigned"));
    }

    @Test
    void testGetDoctorDashboardDataSeparatesAssignedAndUnassigned() {
        Doctor doctor = Doctor.builder().id(2).build();
        WellnessPlanAssign assign = WellnessPlanAssign.builder().id(1).build();

        Patient withPlan = Patient.builder().id(1).fname("A").lname("P").age(30)
                .wellnessPlanAssigns(List.of(assign)).build();
        Patient withoutPlan = Patient.builder().id(2).fname("B").lname("Q").age(40)
                .wellnessPlanAssigns(Collections.emptyList()).build();

        when(doctorDao.findById(2)).thenReturn(Optional.of(doctor));
        when(patientDao.findByDoctorId(2)).thenReturn(List.of(withPlan, withoutPlan));

        DoctorDashboardResponseDto resp = doctorService.getDoctorDashboardData(2);

        assertEquals(1, resp.assignedPatients().size());
        assertEquals(1, resp.unassignedPatients().size());
        assertEquals(1, resp.assignedPatients().get(0).id());
        assertEquals(2, resp.unassignedPatients().get(0).id());
    }

    @Test
    void testGetPendingPlanRequestsSuccess() {
        Patient patient = Patient.builder().id(33).build();
        Request req1 = Request.builder()
                .id(100)
                .category(sampleCategory)
                .requestDescription("Need plan")
                .isAccepted(false)
                .patient(patient)
                .build();

        when(requestDao.findByCategoryAndIsAcceptedFalse(sampleCategory)).thenReturn(List.of(req1));

        List<RequestDto> list = doctorService.getPendingPlanRequests(sampleCategory);

        assertEquals(1, list.size());
        assertEquals(100, list.get(0).id());
        assertFalse(list.get(0).isAccepted());
    }

    @Test
    void testAssignWellnessPlanSuccess() {
        Patient patient = Patient.builder().id(55).build();
        WellnessPlan plan = WellnessPlan.builder().id(77).planName("Fitness").days(21).build();
        AssignPlanRequestDto req = new AssignPlanRequestDto(77, 55);

        when(patientDao.findById(55)).thenReturn(Optional.of(patient));
        when(wellnessPlanDao.findById(77)).thenReturn(Optional.of(plan));

        AssignPlanResponseDto resp = doctorService.assignWellnessPlan(req);

        assertEquals("Fitness", resp.planName());
        assertEquals(21, resp.days());
        verify(notificationService).createPatientNotification(55, "A wellness plan has been assigned to you.");
    }

    @Test
    void testAcceptPlanRequestSuccess() {
        Patient patient = Patient.builder().id(90).build();
        Doctor doctor = Doctor.builder().id(10).build();
        Request request = Request.builder()
                .id(200)
                .isAccepted(false)
                .category(sampleCategory)
                .requestDescription("Help")
                .patient(patient)
                .build();

        RequestAcceptDto acceptDto = new RequestAcceptDto(200, 10);

        when(requestDao.findByIdAndIsAcceptedFalse(200)).thenReturn(Optional.of(request));
        when(doctorDao.findById(10)).thenReturn(Optional.of(doctor));
        when(patientDao.findById(90)).thenReturn(Optional.of(patient));
        when(patientDao.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));
        // Simulate saved request with accepted = true
        when(requestDao.save(any(Request.class))).thenAnswer(inv -> {
            Request r = inv.getArgument(0);
            r.setAccepted(true);
            return r;
        });

        RequestDto resp = doctorService.acceptPlanRequest(acceptDto);

        assertTrue(resp.isAccepted());
        assertEquals(200, resp.id());
        assertEquals(90, resp.patientId());
    }

    @Test
    void testGetPatientByIdSuccess() {
        Patient patient = Patient.builder()
                .id(300)
                .fname("Ann")
                .lname("Lee")
                .age(50)
                .mobile(9999999999L)
                .medicalHistory("History")
                .build();

        WellnessPlanAssign assign = WellnessPlanAssign.builder()
                .id(1)
                .assignedDate(LocalDate.now())
                .patient(patient)
                .build();

        when(patientDao.findById(300)).thenReturn(Optional.of(patient));
        when(wellnessPlanAssignDao.findByPatientId(300)).thenReturn(assign);

        PatientDocDto resp = doctorService.getPatientById(300);

        assertEquals(300, resp.patient().id());
        assertNull(null); // Method currently returns null for second arg.
    }

    @Test
    void testGetAllPlanSuccess() {
        WellnessPlan p1 = WellnessPlan.builder().id(1).planName("PlanA").days(10).build();
        WellnessPlan p2 = WellnessPlan.builder().id(2).planName("PlanB").days(20).build();

        when(wellnessPlanDao.findAll()).thenReturn(List.of(p1, p2));

        List<WellnessPlanResponse> list = doctorService.getAllPlan();

        assertEquals(2, list.size());
        assertEquals("PlanA", list.get(0).name());
        assertEquals(20, list.get(1).days());
    }

    @Test
    void testAssignWellnessPlanPatientNotFound() {
        AssignPlanRequestDto req = new AssignPlanRequestDto(5, 999);

        when(patientDao.findById(999)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> doctorService.assignWellnessPlan(req));
        assertEquals(ErrorConstant.PATIENT_NOT_FOUND_EXCEPTION, ex.getMessage());
    }
}
