package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.DoctorNotificationDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dao.PatientNotificationDao;
import com.cts.pwms_Backend.dto.NotificationDto;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.DoctorNotification;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.PatientNotification;
import com.cts.pwms_Backend.serviceImplementation.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceImplTest {

    @Mock
    private DoctorNotificationDao doctorNotificationDao;

    @Mock
    private PatientNotificationDao patientNotificationDao;

    @Mock
    private DoctorDao doctorDao;

    @Mock
    private PatientDao patientDao;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private Doctor doctor;
    private Patient patient;
    private DoctorNotification doctorNotification;
    private PatientNotification patientNotification;

    @BeforeEach
    void setUp() {
        doctor = new Doctor();
        doctor.setId(1);

        patient = new Patient();
        patient.setId(1);

        doctorNotification = new DoctorNotification();
        doctorNotification.setId(1);
        doctorNotification.setDoctor(doctor);
        doctorNotification.setDescription("Test Doctor Notification");
        doctorNotification.setSeen(false);
        doctorNotification.setTimestamp(LocalDateTime.now());

        patientNotification = new PatientNotification();
        patientNotification.setId(1);
        patientNotification.setPatient(patient);
        patientNotification.setDescription("Test Patient Notification");
        patientNotification.setSeen(false);
        patientNotification.setTimestamp(LocalDateTime.now());
    }

    @Test
    void testCreateDoctorNotification() {
        when(doctorDao.findById(1)).thenReturn(Optional.of(doctor));

        notificationService.createDoctorNotification(1, "New Doctor Notification");

        ArgumentCaptor<DoctorNotification> captor = ArgumentCaptor.forClass(DoctorNotification.class);
        verify(doctorNotificationDao, times(1)).save(captor.capture());

        DoctorNotification savedNotification = captor.getValue();
        assertEquals("New Doctor Notification", savedNotification.getDescription());
        assertFalse(savedNotification.isSeen());
        assertEquals(doctor, savedNotification.getDoctor());
    }

    @Test
    void testCreatePatientNotification() {
        when(patientDao.findById(1)).thenReturn(Optional.of(patient));

        notificationService.createPatientNotification(1, "New Patient Notification");

        ArgumentCaptor<PatientNotification> captor = ArgumentCaptor.forClass(PatientNotification.class);
        verify(patientNotificationDao, times(1)).save(captor.capture());

        PatientNotification savedNotification = captor.getValue();
        assertEquals("New Patient Notification", savedNotification.getDescription());
        assertFalse(savedNotification.isSeen());
        assertEquals(patient, savedNotification.getPatient());
    }

    @Test
    void testMarkDoctorNotificationAsSeen() {
        when(doctorNotificationDao.findById(1)).thenReturn(Optional.of(doctorNotification));

        notificationService.markDoctorNotificationAsSeen(1);

        verify(doctorNotificationDao, times(1)).save(doctorNotification);
        assertTrue(doctorNotification.isSeen());
    }

    @Test
    void testMarkDoctorNotificationAsSeen_NotFound() {
        when(doctorNotificationDao.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> {
            notificationService.markDoctorNotificationAsSeen(1);
        });
    }

    @Test
    void testMarkPatientNotificationAsSeen() {
        when(patientNotificationDao.findById(1)).thenReturn(Optional.of(patientNotification));

        notificationService.markPatientNotificationAsSeen(1);

        verify(patientNotificationDao, times(1)).save(patientNotification);
        assertTrue(patientNotification.isSeen());
    }

    @Test
    void testMarkPatientNotificationAsSeen_NotFound() {
        when(patientNotificationDao.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> {
            notificationService.markPatientNotificationAsSeen(1);
        });
    }

    @Test
    void testFetchDoctorNotifications() {
        when(doctorNotificationDao.findByDoctorIdOrderByTimestampDesc(1)).thenReturn(Collections.singletonList(doctorNotification));

        List<NotificationDto> result = notificationService.fetchDoctorNotifications(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        NotificationDto dto = result.get(0);
        assertEquals(doctorNotification.getId(), dto.id());
        assertEquals(doctorNotification.getDoctor().getId(), dto.userId());
        assertEquals(doctorNotification.getDescription(), dto.description());
        assertEquals(doctorNotification.isSeen(), dto.isSeen());
    }

    @Test
    void testFetchPatientNotifications() {
        when(patientNotificationDao.findByPatientIdOrderByTimestampDesc(1)).thenReturn(Collections.singletonList(patientNotification));

        List<NotificationDto> result = notificationService.fetchPatientNotifications(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        NotificationDto dto = result.get(0);
        assertEquals(patientNotification.getId(), dto.id());
        assertEquals(patientNotification.getPatient().getId(), dto.userId());
        assertEquals(patientNotification.getDescription(), dto.description());
        assertEquals(patientNotification.isSeen(), dto.isSeen());
    }
}
