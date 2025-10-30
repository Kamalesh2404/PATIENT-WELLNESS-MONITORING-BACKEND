package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dao.WellnessPlanAssignDao;
import com.cts.pwms_Backend.dao.WellnessPlanDao;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.enums.Category;
import com.cts.pwms_Backend.enums.ErrorConstant;

import com.cts.pwms_Backend.dao.*;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.enums.TaskStatus;

import com.cts.pwms_Backend.exception.EntityNotFoundException;

import com.cts.pwms_Backend.model.*;

import com.cts.pwms_Backend.service.DoctorService;
import com.cts.pwms_Backend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
    private NotificationService notificationService;

    @Autowired
    private WellnessPlanAssignDao wellnessPlanAssignDao;

    @Autowired
    private PatientDao patientDao;
    @Autowired
    private WellnessPlanDao wellnessPlanDao;

    @Autowired
    private DoctorDao doctorDao;

    public DoctorSignUpResponseDto editProfile(int id, Long mobile) {

        Doctor doctor = doctorDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Doctor not found with ID: " + id));

        doctor.setMobile(mobile);
        doctor = doctorDao.save(doctor);

        return new DoctorSignUpResponseDto(doctor.getId(), doctor.getFname(), doctor.getLname(), doctor.getTotalExperience(), doctor.getDepartment(), doctor.getMobile());
    }


    @Override
    public CreateAndAssignWellnessPlanResponseDto createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) {
        Optional<Patient> checkPatientOpt = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId());

        checkPatientOpt.orElseThrow(() ->

                new EntityNotFoundException(ErrorConstant.PATIENT_NOT_FOUND_EXCEPTION));

        String description = "A new wellness plan has been created and assigned to you.";
        notificationService.createPatientNotification(createAndAssignWellnessPlanRequestDto.patientId(), description);

        WellnessPlan createdPlan = wellnessPlanService.createWellnessPlan(createAndAssignWellnessPlanRequestDto);

        return new CreateAndAssignWellnessPlanResponseDto(createdPlan.getDays());

    }


    @Override
    public PatientAdherenceResponseDto calculateAdherence(int patientId) {
        Patient patient = patientDao.findById(patientId).orElseThrow(() -> new EntityNotFoundException("Patient not found"));

        List<WellnessPlanAssign> assignments = patient.getWellnessPlanAssigns();
        if (assignments.isEmpty()) {
            throw new EntityNotFoundException("No wellness plan assigned to this patient");
        }

        WellnessPlan assignedPlan = assignments.get(assignments.size() - 1).getWellnessPlan();
        int totalDays = assignedPlan.getDays();
        int daysCompleted = 0;

        List<WellnessPlanTask> allTasks = assignedPlan.getWellnessPlanTasks(); // ✅ Get tasks from the plan

        int completed = 0;
        int notCompleted = 0;
        int notStarted = 0;

        Map<Integer, List<WellnessPlanTask>> tasksByDay = allTasks.stream().collect(Collectors.groupingBy(WellnessPlanTask::getDayNumber));

        String[][] trackerArray = new String[tasksByDay.size()][];
        int dayIndex = 0;

        for (Map.Entry<Integer, List<WellnessPlanTask>> entry : tasksByDay.entrySet()) {
            int dayNumber = entry.getKey();
            List<WellnessPlanTask> dayTasks = entry.getValue();

            trackerArray[dayIndex] = new String[dayTasks.size() + 1];
            trackerArray[dayIndex][0] = String.valueOf(dayNumber);

            boolean allCompleted = true;

            for (int j = 0; j < dayTasks.size(); j++) {
                List<Tracker> trackers = dayTasks.get(j).getTrackers();
                TaskStatus status = trackers.get(0).getTaskStatus(); // assuming one tracker per task per day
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

        return PatientAdherenceResponseDto.builder().adherencePercent(adherence).numberOfDaysCompleted(daysCompleted).totalNumberOfDays(totalDays).trackerArray(trackerArray).build();
    }


    @Autowired
    private RequestDao requestDao;


    @Override
    public DoctorDashboardResponseDto getDoctorDashboardData(int doctorId) {
        Doctor doctor = doctorDao.findById(doctorId).orElseThrow(() -> new EntityNotFoundException("Doctor not found"));

        List<Patient> allPatients = patientDao.findByDoctorId(doctorId);

        List<Patient> assigned = new ArrayList<>();
        List<Patient> unassigned = new ArrayList<>();

        for (Patient patient : allPatients) {
            List<WellnessPlanAssign> assignments = patient.getWellnessPlanAssigns();
            if (assignments != null && !assignments.isEmpty()) {
                assigned.add(patient);
            } else {
                unassigned.add(patient);
            }
        }

        List<Request> matchingRequests = requestDao.findAll().stream().filter(req -> req.getCategory() == doctor.getDepartment()).collect(Collectors.toList());

        return DoctorDashboardResponseDto.builder().assignedPatients(assigned).unassignedPatients(unassigned).matchingRequests(matchingRequests).build();
    }

    @Override
    public List<RequestDto> getPendingPlanRequests(Category category) {
        List<Request> pendingRequests = requestDao.findByCategoryAndIsAcceptedFalse(category);
        return pendingRequests.stream()
                .map((request) -> {
                    return RequestDto.builder()
                            .category(request.getCategory())
                            .requestDescription(request.getRequestDescription())
                            .isAccepted(request.isAccepted())
                            .patientId(request.getPatient().getId())
                            .id(request.getId())
                            .build();

                })
                .collect(Collectors.toList());
    }


    @Override
    public AssignPlanResponseDto assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto) {

        Patient patient = patientDao.findById(assignPlanRequestDto.patientId()).orElseThrow(() -> {
            return new EntityNotFoundException(ErrorConstant.PATIENT_NOT_FOUND_EXCEPTION);
        });

        WellnessPlan planToAssign = wellnessPlanDao.findById(assignPlanRequestDto.planId()).orElseThrow(() -> {
            return new EntityNotFoundException(ErrorConstant.WELLLNESSPLAN_NOT_FOUND_EXCEPTION);
        });

        String description = "A wellness plan has been assigned to you.";
        notificationService.createPatientNotification(assignPlanRequestDto.patientId(), description);

        return new AssignPlanResponseDto(planToAssign.getPlanName(),planToAssign.getDays());
    }

    @Override
    public RequestDto acceptPlanRequest(RequestAcceptDto requestAcceptDto) {

        Request request = requestDao.findByIdAndIsAcceptedFalse(requestAcceptDto.requestId())
                .orElseThrow(() -> new EntityNotFoundException("Request not found with id: " + requestAcceptDto.requestId() + " or already accepted"));

        Doctor doctor = doctorDao.findById(requestAcceptDto.doctorId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found with id: " + requestAcceptDto.doctorId()));

        Patient patient = patientDao.findById(request.getPatient().getId())
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + request.getPatient().getId()));

        patient.setDoctor(doctor);
        request.setAccepted(true);
        Patient savedPatient = patientDao.save(patient);
        Request savedRequest = requestDao.save(request);


        return RequestDto.builder()
                .isAccepted(savedRequest.isAccepted())
                .category(savedRequest.getCategory())
                .requestDescription(savedRequest.getRequestDescription())
                .id(savedRequest.getId())
                .patientId(savedPatient.getId())
                .build();
    }

}
