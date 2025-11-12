package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.*;
import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.exception.MobileNumberAlreadyExistException;
import com.cts.pwms_Backend.model.*;
import com.cts.pwms_Backend.projection.DoctorSummary;
import com.cts.pwms_Backend.service.NotificationService;
import com.cts.pwms_Backend.service.PatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.print.Doc;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientDao patientDao;
    @Autowired
    private TrackerDao trackerDao;
    @Autowired
    private DoctorDao doctorDao;
    @Autowired
    private RequestDao requestDao;
    @Autowired
    private WellnessPlanAssignDao wellnessPlanAssignDao;
    @Autowired
    private WellnessPlanTaskDao wellnessPlanTaskDao;
    @Autowired
    private WellnessPlanServiceImpl wellnessPlanService;
    @Autowired
    private NotificationService notificationService;


    public PatientDto editProfile(int id, String s, Long mobile) {
        log.debug("editProfile called patientId={} newMobile={}", id, mobile);

        Patient patient = patientDao.findById(id)
                .orElseThrow(() -> {
                    log.warn("editProfile patient not found patientId={}", id);
                    return new EntityNotFoundException("No patient with id of " + id);
                });
        if (!(patient.getMobile().equals(mobile))) {
            if (patientDao.findByMobile(mobile).isPresent()) {
                log.warn("editProfile duplicate mobile exists as patient patientId={} mobile={}", id, mobile);
                throw new MobileNumberAlreadyExistException("Mobile number already exists as a patient");
            }

            if (doctorDao.findByMobile(mobile).isPresent()) {
                log.warn("editProfile duplicate mobile exists as doctor patientId={} mobile={}", id, mobile);
                throw new MobileNumberAlreadyExistException("Mobile number already exists as a doctor");
            }
        }

        patient.setMedicalHistory(s);
        patient.setMobile(mobile);
        Patient patient1 = patientDao.save(patient);
        notificationService.createPatientNotification(patient1.getId(), "Profile updated successfully");
        log.info("editProfile success patientId={} newMobile={}", patient1.getId(), mobile);

        return new PatientDto(
                patient1.getId(),
                patient1.getFname(),
                patient1.getLname(),
                patient1.getAge(),
                patient1.getMobile(),
                patient1.getMedicalHistory()
        );
    }

    public RequestDto getUnacceptedRequests(int id) {
        log.debug("getUnacceptedRequests called patientId={}", id);
        List<Request> requests = requestDao.findByPatientIdAndIsAcceptedFalse(id);
        if (requests.isEmpty()) {
            log.warn("getUnacceptedRequests none found patientId={}", id);
            throw new EntityNotFoundException("No pending requests found for the patient");
        }
        Request first = requests.getFirst();
        log.info("getUnacceptedRequests success patientId={} requestId={}", id, first.getId());
        return RequestDto.builder()
                .patientId(requests.getFirst().getPatient().getId())
                .id(requests.getFirst().getId())
                .requestDescription(requests.getFirst().getRequestDescription())
                .category(requests.getFirst().getCategory())
                .isAccepted(requests.getFirst().isAccepted())
                .build();
    }

    public PatientDashboardDto getPatientDashboardDetails(int id) {
        log.debug("getPatientDashboardDetails called patientId={}", id);
        Patient patient = patientDao.findById(id)
                .orElseThrow(() -> {
                    log.warn("getPatientDashboardDetails patient not found patientId={}", id);
                    return new EntityNotFoundException("Patient not found with provided ID");
                });

        Doctor doctor = patient.getDoctor();
        if (doctor == null) {
            log.info("getPatientDashboardDetails success patientId={} doctorAssigned=false", id);
            return new PatientDashboardDto(null, null, null);
        }

        DoctorDto doctorDto = DoctorDto.builder()
                .fname(doctor.getFname())
                .lname(doctor.getLname())
                .id(doctor.getId())
                .mobile(doctor.getMobile())
                .totalExperience(doctor.getTotalExperience())
                .build();

        WellnessPlanAssign wellnessPlanAssign = wellnessPlanAssignDao.findByPatientId(id);
        if (wellnessPlanAssign == null) {
            log.info("getPatientDashboardDetails success patientId={} wellnessPlanAssigned=false", id);
            return new PatientDashboardDto(doctorDto, null, null);
        }

        WellnessPlan wellnessPlan = wellnessPlanAssign.getWellnessPlan();
        if (wellnessPlan == null) {
            log.warn("getPatientDashboardDetails wellnessPlan null patientId={} assignId={}", id, wellnessPlanAssign.getId());
            return new PatientDashboardDto(doctorDto, null, null);
        }
        LocalDate assignedDate = wellnessPlanAssign.getAssignedDate();
        long durationInDays = wellnessPlanAssign.getWellnessPlan().getDays();
        LocalDate expiryDate = assignedDate.plusDays(durationInDays);
        LocalDate todayDate = LocalDate.now();
        System.out.println(expiryDate);
        System.out.println(todayDate);
        if (expiryDate.isBefore(todayDate) || expiryDate.isEqual(todayDate)) {
            wellnessPlanService.unassignWellnessPlan(wellnessPlanAssign.getId());
            patient.setDoctor(null);
            patientDao.save(patient);
            return new PatientDashboardDto(null, null, null);
        }
        WellnessPlanDto wellnessPlanDto = wellnessPlanService.get2DArrayWellnessPlanById(wellnessPlan.getId());

        LocalDate date = wellnessPlanAssign.getAssignedDate();
        LocalDate today = LocalDate.now();
        long daysPassed = ChronoUnit.DAYS.between(date, today);
        long currentDayNumber = daysPassed + 1;

        List<WellnessPlanTask> tasksForToday = wellnessPlanTaskDao.findByWellnessPlanIdAndDayNumber(wellnessPlan.getId(), currentDayNumber);
        List<TrackerDTO> trackerDTOList = new ArrayList<>();

        for (WellnessPlanTask task : tasksForToday) {
            Tracker tracker = trackerDao.findByWellnessPlanAssignIdAndWellnessPlanTaskId(wellnessPlanAssign.getId(), task.getId());
            TaskStatus taskStatus;
            if (tracker == null) {
                taskStatus = TaskStatus.Not_Started;
            } else {
                taskStatus = tracker.getTaskStatus();
            }

            TrackerDTO trackerDto = new TrackerDTO(
                    tracker.getId(),
                    task.getTaskName(),
                    task.getTaskNumber(),
                    taskStatus
            );
            trackerDTOList.add(trackerDto);
        }

        log.info("getPatientDashboardDetails success patientId={} doctorId={} tasksToday={}",
                id, doctor.getId(), trackerDTOList.size());

        // Return the full DTO
        return new PatientDashboardDto(doctorDto, wellnessPlanDto, trackerDTOList);
    }

    @Override
    public RequestDto createPlanRequest(CreateRequestDto requestDto) {
        log.debug("createPlanRequest called patientId={} category={}", requestDto.getPatientId(), requestDto.getCategory());
        Patient patient = patientDao.findById(requestDto.getPatientId())
                .orElseThrow(() -> {
                    log.warn("createPlanRequest patient not found patientId={}", requestDto.getPatientId());
                    return new EntityNotFoundException("No patient with ID: " + requestDto.getPatientId());
                });

        Request newRequest = Request.builder()
                .requestDescription(requestDto.getRequestDescription())
                .category(requestDto.getCategory())
                .isAccepted(false)
                .patient(patient)
                .build();
        Request savedRequest = requestDao.save(newRequest);
        notificationService.createPatientNotification(patient.getId(), "New request created.");
        log.info("createPlanRequest success requestId={} patientId={}", savedRequest.getId(), patient.getId());

        return RequestDto.builder()
                .patientId(savedRequest.getPatient().getId())
                .isAccepted(savedRequest.isAccepted())
                .requestDescription(savedRequest.getRequestDescription())
                .category(savedRequest.getCategory())
                .id(savedRequest.getId())
                .build();
    }
}
