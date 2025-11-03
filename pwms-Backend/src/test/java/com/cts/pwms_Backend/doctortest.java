package com.cts.pwms_Backend;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.dto.DoctorSignUpResponseDto;
import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.WellnessPlan;
import com.cts.pwms_Backend.service.NotificationService;
import com.cts.pwms_Backend.serviceImplementation.DoctorServiceImpl;
import com.cts.pwms_Backend.serviceImplementation.WellnessPlanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceImplTest {

    @Mock
    private DoctorDao doctorDao;

    @Mock
    private PatientDao patientDao;

    @Mock
    private WellnessPlanServiceImpl wellnessPlanService; // Note: Mocking the implementation class for simplicity here

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private DoctorServiceImpl doctorService;

    private Doctor testDoctor;
    private Patient testPatient;
    private CreateAndAssignWellnessPlanRequestDto createPlanRequest;

    @BeforeEach
    void setUp() {
        // Sample data for Doctor
        testDoctor = new Doctor();
        testDoctor.setId(1);
        testDoctor.setFname("Dr. Alice");
        testDoctor.setLname("Smith");
        testDoctor.setMobile(1234567890L);
        testDoctor.setTotalExperience(10);
        testDoctor.setDepartment(Category.CARDIOLOGY);

        // Sample data for Patient
        testPatient = new Patient();
        testPatient.setId(101);

        // Sample DTO for CreateAndAssignWellnessPlan
        createPlanRequest = new CreateAndAssignWellnessPlanRequestDto(
                "Custom Plan",
                7,
                new String[][] {
                        {"France", "Blue"},
                        {"Ireland", "Green"}
                },
                1
        );
    }

    // ... inside DoctorServiceImplTest class

    @Test
    @DisplayName("Should successfully edit doctor profile and return updated DTO")
    void editProfile_Success() {
        // Arrange
        int doctorId = 1;
        Long newMobile = 9876543210L;

        // Mock the findById call
        when(doctorDao.findById(doctorId)).thenReturn(Optional.of(testDoctor));

        // Mock the save call (it returns the updated object)
        Doctor updatedDoctor = new Doctor();
        updatedDoctor.setId(testDoctor.getId());
        updatedDoctor.setFname(testDoctor.getFname());
        updatedDoctor.setLname(testDoctor.getLname());
        updatedDoctor.setTotalExperience(testDoctor.getTotalExperience());
        updatedDoctor.setDepartment(testDoctor.getDepartment());
        updatedDoctor.setMobile(newMobile);

        when(doctorDao.save(any(Doctor.class))).thenReturn(updatedDoctor);

        // Act
        DoctorSignUpResponseDto result = doctorService.editProfile(doctorId, newMobile);

        // Assert
        // 1. Verify the result DTO is correct
        assertNotNull(result);
        assertEquals(doctorId, result.doctorId());
        assertEquals(newMobile, result.mobile());

        // 2. Verify that the correct dependencies were called **with the correct parameters**
        verify(doctorDao, times(1)).findById(doctorId);

        // Verify that the save method was called exactly once
        verify(doctorDao, times(1)).save(testDoctor);

        // Ensure the Doctor object was modified before save
        assertEquals(newMobile, testDoctor.getMobile(), "Doctor's mobile should be updated before saving");
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException when doctor ID is not found for editProfile")
    void editProfile_DoctorNotFound() {
        // Arrange
        int doctorId = 99;
        Long newMobile = 9876543210L;
        when(doctorDao.findById(doctorId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () ->
                doctorService.editProfile(doctorId, newMobile)
        );

        // Verify that save was **NOT** called
        verify(doctorDao, never()).save(any(Doctor.class));
    }
}