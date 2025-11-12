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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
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

        log.debug("editProfile called doctorId={} newMobile={}", id, mobile);
        log.warn("editProfile duplicate mobile exists as patient doctorId={} mobile={}", id, mobile);
        Doctor doctor = doctorDao.findById(id).orElseThrow(() -> {
            log.warn("editProfile doctor not found doctorId={}", id);
            return new EntityNotFoundException("Doctor not found with ID: " + id);
        });

        if (!(doctor.getMobile().equals(mobile))) {
            if (patientDao.findByMobile(mobile).isPresent()) {
                throw new MobileNumberAlreadyExistException("Mobile number already exists as a patient");
            }

            if (doctorDao.findByMobile(mobile).isPresent()) {
                log.warn("editProfile duplicate mobile exists as doctor doctorId={} mobile={}", id, mobile);
                throw new MobileNumberAlreadyExistException("Mobile number already exists as a doctor");
            }
        }


        doctor.setMobile(mobile);
        doctor = doctorDao.save(doctor);
        notificationService.createDoctorNotification(doctor.getId(), "Profile data successfully changed.");
        log.info("editProfile success doctorId={} newMobile={}", doctor.getId(), mobile);
        return new DoctorSignUpResponseDto(doctor.getId(), doctor.getFname(), doctor.getLname(), doctor.getTotalExperience(), doctor.getDepartment(), doctor.getMobile());
    }


    @Override
    public CreateAndAssignWellnessPlanResponseDto createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto) {
        log.debug("createAndAssignWellnessPlan called patientId={}", createAndAssignWellnessPlanRequestDto.patientId());
        Optional<Patient> checkPatientOpt = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId());
        checkPatientOpt.orElseThrow(() -> {
            log.warn("createAndAssignWellnessPlan patient not found patientId={}", createAndAssignWellnessPlanRequestDto.patientId());
            return new EntityNotFoundException(ErrorConstant.PATIENT_NOT_FOUND_EXCEPTION);
        });

        String description = "A new wellness plan has been created and assigned to you.";
        WellnessPlan createdPlan = wellnessPlanService.createAndAssignWellnessPlan(createAndAssignWellnessPlanRequestDto);
        notificationService.createPatientNotification(createAndAssignWellnessPlanRequestDto.patientId(), description);
        log.info("createAndAssignWellnessPlan success patientId={} planDays={}", createAndAssignWellnessPlanRequestDto.patientId(), createdPlan.getDays());
        return new CreateAndAssignWellnessPlanResponseDto(createdPlan.getDays());
    }


    @Override
    public PatientAdherenceResponseDto calculateAdherence(int patientId) {
        log.debug("calculateAdherence called patientId={}", patientId);
        Patient patient = patientDao.findById(patientId).orElseThrow(() -> {
            log.warn("calculateAdherence patient not found patientId={}", patientId);
            return new EntityNotFoundException("Patient not found");
        });

        List<WellnessPlanAssign> assignments = patient.getWellnessPlanAssigns();
        if (assignments.isEmpty()) {
            log.warn("calculateAdherence no wellness plan assigned patientId={}", patientId);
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
                log.warn("calculateAdherence invalid day number format value='{}' patientId={}", dayEntry[0], patientId);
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

        log.info("calculateAdherence success patientId={} adherencePercent={}", patientId, adherence);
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
        log.debug("getDoctorDashboardData called doctorId={}", doctorId);
        Doctor doctor = doctorDao.findById(doctorId).orElseThrow(() -> {
            log.warn("getDoctorDashboardData doctor not found doctorId={}", doctorId);
            return new EntityNotFoundException("Doctor not found");
        });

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

        log.info("getDoctorDashboardData success doctorId={} assignedCount={} unassignedCount={}",
                doctorId, assignedPDto.size(), unassignedPDto.size());

        return DoctorDashboardResponseDto.builder().assignedPatients(assignedPDto).unassignedPatients(unassignedPDto).build();
    }

    @Override
    public List<RequestDto> getPendingPlanRequests(Category category) {
        log.debug("getPendingPlanRequests called category={}", category);
        List<Request> pendingRequests = requestDao.findByCategoryAndIsAcceptedFalse(category);
        List<RequestDto> result = pendingRequests.stream()
                .map(request -> RequestDto.builder()
                        .category(request.getCategory())
                        .requestDescription(request.getRequestDescription())
                        .isAccepted(request.isAccepted())
                        .patientId(request.getPatient().getId())
                        .id(request.getId())
                        .build()
                )
                .collect(Collectors.toList());
        if (result.isEmpty()) {
            log.warn("getPendingPlanRequests empty category={}", category);
        } else {
            log.info("getPendingPlanRequests success category={} count={}", category, result.size());
        }
        return result;
    }


    @Override
    public AssignPlanResponseDto assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto) {
        log.debug("assignWellnessPlan called patientId={} planId={}", assignPlanRequestDto.patientId(), assignPlanRequestDto.planId());

        Patient patient = patientDao.findById(assignPlanRequestDto.patientId()).orElseThrow(() -> {
            log.warn("assignWellnessPlan patient not found patientId={}", assignPlanRequestDto.patientId());
            return new EntityNotFoundException(ErrorConstant.PATIENT_NOT_FOUND_EXCEPTION);
        });

        WellnessPlan planToAssign = wellnessPlanDao.findById(assignPlanRequestDto.planId()).orElseThrow(() -> {
            log.warn("assignWellnessPlan plan not found planId={}", assignPlanRequestDto.planId());
            return new EntityNotFoundException(ErrorConstant.WELLLNESSPLAN_NOT_FOUND_EXCEPTION);
        });

        wellnessPlanService.assignWellnessPlan(planToAssign, patient);
        String description = "A wellness plan has been assigned to you.";
        notificationService.createPatientNotification(assignPlanRequestDto.patientId(), description);
        log.info("assignWellnessPlan success patientId={} planId={}", assignPlanRequestDto.patientId(), assignPlanRequestDto.planId());
        return new AssignPlanResponseDto(planToAssign.getPlanName(), planToAssign.getDays());
    }

    @Override
    public RequestDto acceptPlanRequest(RequestAcceptDto requestAcceptDto) {
        log.debug("acceptPlanRequest called requestId={} doctorId={}", requestAcceptDto.requestId(), requestAcceptDto.doctorId());

        Request request = requestDao.findByIdAndIsAcceptedFalse(requestAcceptDto.requestId())
                .orElseThrow(() -> {
                    log.warn("acceptPlanRequest request not found or already accepted requestId={}", requestAcceptDto.requestId());
                    return new EntityNotFoundException("Request not found with id: " + requestAcceptDto.requestId() + " or already accepted");
                });

        Doctor doctor = doctorDao.findById(requestAcceptDto.doctorId())
                .orElseThrow(() -> {
                    log.warn("acceptPlanRequest doctor not found doctorId={}", requestAcceptDto.doctorId());
                    return new EntityNotFoundException("Doctor not found with id: " + requestAcceptDto.doctorId());
                });

        Patient patient = patientDao.findById(request.getPatient().getId())
                .orElseThrow(() -> {
                    log.warn("acceptPlanRequest patient not found patientId={}", request.getPatient().getId());
                    return new EntityNotFoundException("Patient not found with id: " + request.getPatient().getId());
                });

        patient.setDoctor(doctor);
        request.setAccepted(true);
        Patient savedPatient = patientDao.save(patient);
        Request savedRequest = requestDao.save(request);

        log.info("acceptPlanRequest success requestId={} patientId={} doctorId={}",
                savedRequest.getId(), savedPatient.getId(), doctor.getId());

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
        log.debug("getPatientById called patientId={}", id);
        Patient patient = patientDao.findById(id).orElseThrow(() -> {
            log.warn("getPatientById patient not found patientId={}", id);
            return new EntityNotFoundException("Patient not found with id: " + id);
        });
        WellnessPlanAssign wellnessPlanAssign = wellnessPlanAssignDao.findByPatientId(id);
        if (wellnessPlanAssign == null) {
            log.info("getPatientById success patientId={} assigned=false", id);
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
        log.info("getPatientById success patientId={} assigned=true assignedDate={}", id, assignedDate);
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
        log.debug("getAllPlan called");
        List<WellnessPlanResponse> wellnessPlans = wellnessPlanDao.findAll().stream()
                .map(plan -> WellnessPlanResponse.builder()
                        .id(plan.getId())
                        .name(plan.getPlanName())
                        .days(plan.getDays())
                        .build()
                ).toList();
        if (wellnessPlans.isEmpty()) {
            log.warn("getAllPlan empty");
        } else {
            log.info("getAllPlan success count={}", wellnessPlans.size());
        }
        return wellnessPlans;
    }
}
