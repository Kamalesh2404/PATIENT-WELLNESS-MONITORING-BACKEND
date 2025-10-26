package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.exception.EntityNotFoundException;

import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dao.WellnessPlanAssignDao;
import com.cts.pwms_Backend.dao.WellnessPlanDao;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;

import com.cts.pwms_Backend.dto.DoctorSignUpResponseDto;
import com.cts.pwms_Backend.model.Doctor;

import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.WellnessPlan;
import com.cts.pwms_Backend.model.WellnessPlanAssign;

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
    private WellnessPlanAssignDao wellnessPlanAssignDao;

    @Autowired
    private PatientDao patientDao;
    @Autowired
    private WellnessPlanDao wellnessPlanDao;

    @Autowired
    private DoctorDao doctorDao;
    public DoctorSignUpResponseDto editProfile(int id, Long mobile) {

        Doctor doctor = doctorDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));

        doctor.setMobile(mobile);
        doctor = doctorDao.save(doctor);

        return new DoctorSignUpResponseDto(
                doctor.getId(),
                doctor.getFname(),
                doctor.getLname(),
                doctor.getTotalExperience(),
                doctor.getMobile()
        );
    }


    @Override
    public WellnessPlanAssign createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto)  {
        Optional<Patient> checkPatientOpt = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId());

        checkPatientOpt.orElseThrow(()->
                new EntityNotFoundException("Patient Not Found"));

        WellnessPlan createdPlan = wellnessPlanService.createWellnessPlan(createAndAssignWellnessPlanRequestDto);

        return wellnessPlanService.assignWellnessPlan(createdPlan, checkPatientOpt.get());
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



    @Override
    public WellnessPlanAssign assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto) {

        Patient patient = patientDao.findById(assignPlanRequestDto.patientId())
                .orElseThrow(() -> {
                    return new EntityNotFoundException("Patient Not Found");
                });

        WellnessPlan planToAssign = wellnessPlanDao.findById(assignPlanRequestDto.planId())
                .orElseThrow(() -> {return new EntityNotFoundException("Wellness Plan Not Found");});


        return wellnessPlanService.assignWellnessPlan(planToAssign, patient);
    }

}
