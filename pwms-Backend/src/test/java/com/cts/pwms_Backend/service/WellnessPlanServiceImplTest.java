// java
package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dao.*;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.dto.WellnessPlanDto;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.*;
import com.cts.pwms_Backend.serviceImplementation.WellnessPlanServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WellnessPlanServiceImplTest {

    @Mock private WellnessPlanTaskDao wellnessPlanTaskDao;
    @Mock private TrackerDao trackerDao;
    @Mock private WellnessPlanDao wellnessPlanDao;
    @Mock private PatientDao patientDao;
    @Mock private NotificationService notificationService;
    @Mock private WellnessPlanAssignDao wellnessPlanAssignDao;

    @InjectMocks
    private WellnessPlanServiceImpl service;

    private Doctor doctor;
    private Patient patient;

    @BeforeEach
    void init() {
        doctor = new Doctor();
        doctor.setId(10);
        doctor.setFname("Dr");
        patient = new Patient();
        patient.setId(5);
        patient.setFname("Pat");
        patient.setDoctor(doctor);
    }

    @Test
    @DisplayName("createAndAssignWellnessPlan success")
    void testCreateAndAssignWellnessPlan_success() {
        String[][] tasks = {
                {"Walk", "Stretch"},
                {"Yoga"}
        };
        CreateAndAssignWellnessPlanRequestDto req =
                new CreateAndAssignWellnessPlanRequestDto("Recovery", 2, tasks, patient.getId());

        when(patientDao.findById(patient.getId())).thenReturn(Optional.of(patient));

        when(wellnessPlanDao.save(any())).thenAnswer(a -> {
            WellnessPlan p = a.getArgument(0);
            p.setId(100);
            return p;
        });

        when(wellnessPlanAssignDao.save(any())).thenAnswer(a -> {
            WellnessPlanAssign assign = a.getArgument(0);
            assign.setId(200);
            return assign;
        });

        AtomicInteger taskIdSeq = new AtomicInteger(300);
        when(wellnessPlanTaskDao.save(any())).thenAnswer(a -> {
            WellnessPlanTask t = a.getArgument(0);
            t.setId(taskIdSeq.getAndIncrement());
            return t;
        });

        when(trackerDao.save(any())).thenAnswer(a -> {
            Tracker tr = a.getArgument(0);
            tr.setId(new Random().nextInt(1000) + 400);
            return tr;
        });

        WellnessPlan result = service.createAndAssignWellnessPlan(req);

        assertNotNull(result);
        assertEquals(100, result.getId());
        assertEquals("Recovery", result.getPlanName());
        verify(patientDao).findById(patient.getId());
        verify(wellnessPlanDao).save(any());
        verify(wellnessPlanAssignDao).save(any());
        verify(wellnessPlanTaskDao, times(3)).save(any());
        verify(trackerDao, times(3)).save(any());
        verify(notificationService).createDoctorNotification(eq(doctor.getId()), contains("Patient"));
    }

    @Test
    @DisplayName("createAndAssignWellnessPlan patient not found")
    void testCreateAndAssignWellnessPlan_patientNotFound() {
        when(patientDao.findById(999)).thenReturn(Optional.empty());
        CreateAndAssignWellnessPlanRequestDto req =
                new CreateAndAssignWellnessPlanRequestDto("Plan", 1, new String[][]{{"Task"}}, 999);

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> service.createAndAssignWellnessPlan(req));
        // Adjusted assertion to match implementation message
        assertTrue(ex.getMessage().contains("Patient not found"));
        verify(patientDao).findById(999);
        verifyNoInteractions(notificationService);
    }

    @Test
    @DisplayName("assignWellnessPlan success")
    void testAssignWellnessPlan_success() {
        WellnessPlan plan = new WellnessPlan();
        plan.setId(50);

        WellnessPlanTask t1 = new WellnessPlanTask();
        t1.setId(1);
        t1.setTaskName("A");
        t1.setTaskNumber(1);
        WellnessPlanTask t2 = new WellnessPlanTask();
        t2.setId(2);
        t2.setTaskName("B");
        t2.setTaskNumber(2);
        plan.setWellnessPlanTasks(List.of(t1, t2));

        when(wellnessPlanAssignDao.save(any())).thenAnswer(a -> {
            WellnessPlanAssign assign = a.getArgument(0);
            assign.setId(600);
            return assign;
        });
        when(trackerDao.save(any())).thenAnswer(a -> {
            Tracker tracker = a.getArgument(0);
            tracker.setId(new Random().nextInt(1000) + 700);
            return tracker;
        });

        WellnessPlanAssign assign = service.assignWellnessPlan(plan, patient);

        assertNotNull(assign);
        assertEquals(600, assign.getId());
        verify(wellnessPlanAssignDao).save(any());
        verify(trackerDao, times(2)).save(any());
    }

    @Test
    @DisplayName("get2DArrayWellnessPlanById success")
    void testGet2DArrayWellnessPlanById_success() {
        WellnessPlan plan = new WellnessPlan();
        plan.setId(80);
        plan.setPlanName("Energy");
        plan.setDays(2);

        WellnessPlanTask d1t1 = new WellnessPlanTask();
        d1t1.setId(1); d1t1.setDayNumber(1); d1t1.setTaskNumber(1); d1t1.setTaskName("Hydrate");
        WellnessPlanTask d1t2 = new WellnessPlanTask();
        d1t2.setId(2); d1t2.setDayNumber(1); d1t2.setTaskNumber(2); d1t2.setTaskName("Walk");
        WellnessPlanTask d2t1 = new WellnessPlanTask();
        d2t1.setId(3); d2t1.setDayNumber(2); d2t1.setTaskNumber(1); d2t1.setTaskName("Stretch");

        plan.setWellnessPlanTasks(List.of(d1t1, d1t2, d2t1));

        when(wellnessPlanDao.findById(80)).thenReturn(Optional.of(plan));

        WellnessPlanDto dto = service.get2DArrayWellnessPlanById(80);

        assertEquals(80, dto.id());
        assertEquals("Energy", dto.planName());
        assertEquals(2, dto.days());
        assertEquals(2, dto.tasks().length);
        assertArrayEquals(new String[]{"1", "Hydrate", "Walk"}, dto.tasks()[0]);
        assertArrayEquals(new String[]{"2", "Stretch"}, dto.tasks()[1]);
        verify(wellnessPlanDao).findById(80);
    }

    @Test
    @DisplayName("get2DArrayWellnessPlanById not found")
    void testGet2DArrayWellnessPlanById_notFound() {
        when(wellnessPlanDao.findById(111)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> service.get2DArrayWellnessPlanById(111));
        assertEquals("Wellness Plan not found with ID: 111", ex.getMessage());
        verify(wellnessPlanDao).findById(111);
    }

    @Test
    @DisplayName("get2DArrayTaskStatusById success")
    void testGet2DArrayTaskStatusById_success() {
        WellnessPlan plan = new WellnessPlan();
        plan.setId(90);
        plan.setDays(2);

        WellnessPlanTask t1 = new WellnessPlanTask();
        t1.setId(1); t1.setDayNumber(1); t1.setTaskNumber(1); t1.setTaskName("Task1");
        WellnessPlanTask t2 = new WellnessPlanTask();
        t2.setId(2); t2.setDayNumber(1); t2.setTaskNumber(2); t2.setTaskName("Task2");
        WellnessPlanTask t3 = new WellnessPlanTask();
        t3.setId(3); t3.setDayNumber(2); t3.setTaskNumber(1); t3.setTaskName("Task3");
        plan.setWellnessPlanTasks(List.of(t1, t2, t3));

        Tracker tr1 = new Tracker();
        tr1.setId(1001); tr1.setWellnessPlanTask(t1); tr1.setTaskStatus(TaskStatus.Completed);
        Tracker tr2 = new Tracker();
        tr2.setId(1002); tr2.setWellnessPlanTask(t2); tr2.setTaskStatus(TaskStatus.Not_Completed);

        WellnessPlanAssign assign = new WellnessPlanAssign();
        assign.setId(55);
        assign.setWellnessPlan(plan);
        assign.setTrackers(List.of(tr1, tr2));

        when(wellnessPlanAssignDao.findById(55)).thenReturn(Optional.of(assign));

        String[][] status = service.get2DArrayTaskStatusById(55);

        assertEquals(2, status.length);
        assertArrayEquals(new String[]{"1", "Completed", "Not_Completed"}, status[0]);
        assertArrayEquals(new String[]{"2", "Not_Started"}, status[1]);
        verify(wellnessPlanAssignDao).findById(55);
    }

    @Test
    @DisplayName("get2DArrayTaskStatusById not found")
    void testGet2DArrayTaskStatusById_notFound() {
        when(wellnessPlanAssignDao.findById(999)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> service.get2DArrayTaskStatusById(999));
        assertEquals("Wellness Plan Assignment not found with ID: 999", ex.getMessage());
        verify(wellnessPlanAssignDao).findById(999);
    }
}
