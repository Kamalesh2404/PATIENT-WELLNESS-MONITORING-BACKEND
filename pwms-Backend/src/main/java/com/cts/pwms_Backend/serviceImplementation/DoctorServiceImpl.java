package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.*;
import com.cts.pwms_Backend.dto.DoctorDashboardResponseDto;
import com.cts.pwms_Backend.dto.PatientAdherenceResponseDto;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.DoctorNotFoundException;
import com.cts.pwms_Backend.model.*;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.exception.PatientNotFoundException;
import com.cts.pwms_Backend.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {
    @Autowired
    private WellnessPlanServiceImpl wellnessPlanService;

    @Autowired
    private PatientDao patientDao;

    @Override
    public WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) {
        Optional<Patient> checkPatientOpt = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId());

        checkPatientOpt.orElseThrow(() -> new PatientNotFoundException("Patient Not Found"));
        WellnessPlan createdPlan = wellnessPlanService.createWellnessPlan(createAndAssignWellnessPlanRequestDto);

        return wellnessPlanService.assignWellnessPlan(createdPlan, checkPatientOpt.get());
    }

    public WellnessPlanAssign assignWellnessPlan(WellnessPlanAssign wellnessPlanAssign) {
        return wellnessPlanService.assignWellnessPlan(
                wellnessPlanAssign.getWellnessPlan(),
                wellnessPlanAssign.getPatient()
        );
    }

    private final WellnessPlanDao wellnessPlanDao;

    @Override
    public PatientAdherenceResponseDto calculateAdherence(int patientId) {
        Patient patient = patientDao.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found"));

        List<WellnessPlanAssign> assignments = patient.getWellnessPlanAssign();
        if (assignments.isEmpty()) {
            throw new PatientNotFoundException("No wellness plan assigned to this patient");
        }

        WellnessPlan assignedPlan = assignments.get(assignments.size() - 1).getWellnessPlan();
        int totalDays = assignedPlan.getDays();
        int daysCompleted = 0;

        List<WellnessPlanTask> allTasks = assignedPlan.getWellnessPlanTasks(); // ✅ Get tasks from the plan

        int completed = 0;
        int notCompleted = 0;
        int notStarted = 0;

        Map<Integer, List<WellnessPlanTask>> tasksByDay = allTasks.stream()
                .collect(Collectors.groupingBy(WellnessPlanTask::getDayNumber));

        String[][] trackerArray = new String[tasksByDay.size()][];
        int dayIndex = 0;

        for (Map.Entry<Integer, List<WellnessPlanTask>> entry : tasksByDay.entrySet()) {
            int dayNumber = entry.getKey();
            List<WellnessPlanTask> dayTasks = entry.getValue();

            trackerArray[dayIndex] = new String[dayTasks.size() + 1];
            trackerArray[dayIndex][0] = String.valueOf(dayNumber);

            boolean allCompleted = true;

            for (int j = 0; j < dayTasks.size(); j++) {
                TaskStatus status = dayTasks.get(j).getStatus();
                trackerArray[dayIndex][j + 1] = status.name();

                switch (status) {
                    case Completed -> completed++;
                    case Not_Completed -> {
                        notCompleted++;
                        allCompleted = false;
                    }
                    case Not_Started -> {
                        notStarted++;
                        allCompleted = false;
                    }
                }
            }

            if (allCompleted) {
                daysCompleted++;
            }

            dayIndex++;
        }

        int startedTasks = completed + notCompleted;
        float adherence = startedTasks == 0 ? 0f : ((float) completed / startedTasks) * 100;

        return PatientAdherenceResponseDto.builder()
                .adherencePercent(adherence)
                .numberOfDaysCompleted(daysCompleted)
                .totalNumberOfDays(totalDays)
                .trackerArray(trackerArray)
                .build();
    }


    @Autowired
    private RequestDao requestDao;

    @Autowired
    private DoctorDao doctorDao;

    @Override
    public DoctorDashboardResponseDto getDoctorDashboardData(int doctorId) {
        Doctor doctor = doctorDao.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Doctor not found"));

        List<Patient> allPatients = patientDao.findByDoctorId(doctorId);

        List<Patient> assigned = new ArrayList<>();
        List<Patient> unassigned = new ArrayList<>();

        for (Patient patient : allPatients) {
            List<WellnessPlanAssign> assignments = patient.getWellnessPlanAssign();
            if (assignments != null && !assignments.isEmpty()) {
                assigned.add(patient);
            } else {
                unassigned.add(patient);
            }
        }

        List<Request> matchingRequests = requestDao.findAll().stream()
                .filter(req -> req.getCategory() == doctor.getCategory())
                .collect(Collectors.toList());

        return DoctorDashboardResponseDto.builder()
                .assignedPatients(assigned)
                .unassignedPatients(unassigned)
                .matchingRequests(matchingRequests)
                .build();
    }

}