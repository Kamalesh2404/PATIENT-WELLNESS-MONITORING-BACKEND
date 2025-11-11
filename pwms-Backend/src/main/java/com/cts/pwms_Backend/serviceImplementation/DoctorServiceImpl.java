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

import com.cts.pwms_Backend.exception.MobileNumberAlreadyExistException;
import com.cts.pwms_Backend.model.*;

import com.cts.pwms_Backend.service.DoctorService;
import com.cts.pwms_Backend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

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
        if (patientDao.findByMobile(mobile).isPresent()) {
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a patient");
        }

        if (doctorDao.findByMobile(mobile).isPresent()) {
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a doctor");
        }

        Doctor doctor = doctorDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Doctor not found with ID: " + id));

        doctor.setMobile(mobile);
        doctor = doctorDao.save(doctor);
        notificationService.createDoctorNotification(doctor.getId(), "Profile data successfully changed.");
        return new DoctorSignUpResponseDto(doctor.getId(), doctor.getFname(), doctor.getLname(), doctor.getTotalExperience(), doctor.getDepartment(), doctor.getMobile());
    }


    @Override
    public CreateAndAssignWellnessPlanResponseDto createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) {
        Optional<Patient> checkPatientOpt = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId());
        checkPatientOpt.orElseThrow(() ->
                new EntityNotFoundException(ErrorConstant.PATIENT_NOT_FOUND_EXCEPTION));
        String description = "A new wellness plan has been created and assigned to you.";

        WellnessPlan createdPlan = wellnessPlanService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);

        notificationService.createPatientNotification(createAndAssignWellnessPlanRequestDto.patientId(), description);

        return new CreateAndAssignWellnessPlanResponseDto(createdPlan.getDays());

    }


    @Override
    public PatientAdherenceResponseDto calculateAdherence(int patientId) {
        Patient patient = patientDao.findById(patientId).orElseThrow(() -> new EntityNotFoundException("Patient not found"));

        List<WellnessPlanAssign> assignments = patient.getWellnessPlanAssigns();
        if (assignments.isEmpty()) {
            throw new EntityNotFoundException("No wellness plan assigned to this patient");
        }

        WellnessPlanAssign assign = assignments.get(assignments.size() - 1);
        String[][] trackerArray = wellnessPlanService.get2DArrayTaskStatusById(assign.getId());
        WellnessPlanDto plan = wellnessPlanService.get2DArrayWellnessPlanById(assign.getWellnessPlan().getId());
        int totalDays = assign.getWellnessPlan().getDays();
        LocalDate today = LocalDate.now();
        long completedDays = ChronoUnit.DAYS.between(assign.getAssignedDate(), today);
        float totalCompletedTasks = 0.0f;
        float totalTasksDue = 0.0f;

        for (String[] dayEntry : trackerArray) {
            int dayNumber;
            try {
                dayNumber = Integer.parseInt(dayEntry[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid day number format in tracker array.");
                continue;
            }
            if (dayNumber <= completedDays + 1) {
                for (int i = 1; i < dayEntry.length; i++) {
                    totalTasksDue++;
                    String status = dayEntry[i];

                    if ("Completed".equalsIgnoreCase(status)) {
                        totalCompletedTasks++;
                    }
                }
            } else {
                break;
            }
        }

        float adherence;
        if (totalTasksDue == 0) {
            adherence = 0.0f;
        } else {
            adherence = (totalCompletedTasks / totalTasksDue) * 100.0f;
        }


        return PatientAdherenceResponseDto.builder()
                .adherencePercent(adherence)
                .numberOfDaysCompleted((completedDays <= totalDays) ? completedDays : totalDays)
                .totalNumberOfDays(totalDays)
                .trackerArray(trackerArray)
                .assignedPlan(plan)
                .build();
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
        List<PatientDto> assignedPDto = assigned.stream()
                .map((patient) -> {
                    return PatientDto.builder()
                            .age(patient.getAge())
                            .fname(patient.getFname())
                            .lname(patient.getLname())
                            .medicalHistory(patient.getMedicalHistory())
                            .id(patient.getId())
                            .mobile(patient.getMobile())
                            .build();
                }).toList();

        List<PatientDto> unassignedPDto = unassigned.stream()
                .map((patient) -> {
                    return PatientDto.builder()
                            .age(patient.getAge())
                            .fname(patient.getFname())
                            .lname(patient.getLname())
                            .medicalHistory(patient.getMedicalHistory())
                            .id(patient.getId())
                            .mobile(patient.getMobile())
                            .build();
                }).toList();
        return DoctorDashboardResponseDto.builder().assignedPatients(assignedPDto).unassignedPatients(unassignedPDto).build();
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
        wellnessPlanService.assignWellnessPlan(planToAssign, patient);
        String description = "A wellness plan has been assigned to you.";
        notificationService.createPatientNotification(assignPlanRequestDto.patientId(), description);
        return new AssignPlanResponseDto(planToAssign.getPlanName(), planToAssign.getDays());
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

    @Override
    public PatientDocDto getPatientById(int id) {
        Patient patient = patientDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + id));
        WellnessPlanAssign wellnessPlanAssign = wellnessPlanAssignDao.findByPatientId(id);
        if (wellnessPlanAssign == null) {
            PatientDto patientDto = PatientDto.builder()
                    .id(patient.getId())
                    .fname(patient.getFname())
                    .lname(patient.getLname())
                    .age(patient.getAge())
                    .mobile(patient.getMobile())
                    .medicalHistory(patient.getMedicalHistory()).build();
            return new PatientDocDto(patientDto, null);

        }
        LocalDate assignedDate = wellnessPlanAssign.getAssignedDate();
        PatientDto patientDto = PatientDto.builder()
                .id(patient.getId())
                .fname(patient.getFname())
                .lname(patient.getLname())
                .age(patient.getAge())
                .mobile(patient.getMobile())
                .medicalHistory(patient.getMedicalHistory()).build();
        return new PatientDocDto(patientDto, assignedDate);

    }

    public List<WellnessPlanResponse> getAllPlan() {
        List<WellnessPlanResponse> wellnessPlans = wellnessPlanDao.findAll().stream().map((plan) -> {
                    return WellnessPlanResponse.builder()
                            .id(plan.getId())
                            .name(plan.getPlanName())
                            .days(plan.getDays())
                            .build();
                }
        ).toList();
        return wellnessPlans;
    }

}
