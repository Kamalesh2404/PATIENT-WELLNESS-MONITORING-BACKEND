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

        if (patientDao.findByMobile(mobile).isPresent()){
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a patient");
        }

        if (doctorDao.findByMobile(mobile).isPresent()){
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a doctor");
        }
        Patient patient = patientDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No patient with id of " + id));

        patient.setMedicalHistory(s);
        patient.setMobile(mobile);
        Patient patient1 = patientDao.save(patient);
        notificationService.createPatientNotification(patient1.getId(),"Profile updated successfully");
        return new PatientDto(
                patient1.getId(),
                patient1.getFname(),
                patient1.getLname(),
                patient1.getAge(),
                patient1.getMobile(),
                patient1.getMedicalHistory()
        );


    }
    public RequestDto getUnacceptedRequests(int id){
        List<Request> requests = requestDao.findByPatientId(id);
        if (requests.isEmpty()){
            throw new EntityNotFoundException("No pending requests found for the patient");
        }
        return RequestDto.builder()
                .patientId(requests.getFirst().getPatient().getId())
                .id(requests.getFirst().getId())
                .requestDescription(requests.getFirst().getRequestDescription())
                .category(requests.getFirst().getCategory())
                .isAccepted(requests.getFirst().isAccepted())
                .build();
    }

    public PatientDashboardDto getPatientDashboardDetails(int id) {
        Patient patient = patientDao.findById(id).orElseThrow(()->new EntityNotFoundException("Patient not found with provided ID"));
        Doctor doctor = patient.getDoctor();
        if (doctor == null){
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
            return new PatientDashboardDto(doctorDto, null, null);
        }
        WellnessPlan wellnessPlan = wellnessPlanAssign.getWellnessPlan();
        if (wellnessPlan == null) {
            return new PatientDashboardDto(doctorDto, null, null);
        }
        WellnessPlanDto wellnessPlanDto = wellnessPlanService.get2DArrayWellnessPlanById(wellnessPlan.getId());

        LocalDate date = wellnessPlanAssign.getAssignedDate();
        LocalDate today = LocalDate.now();
        long daysPassed = ChronoUnit.DAYS.between(date, today);
        long currentDayNumber = daysPassed + 1;

        List<WellnessPlanTask> tasksForToday = wellnessPlanTaskDao.findByWellnessPlanIdAndDayNumber(wellnessPlan.getId(), currentDayNumber);
        List<TrackerDTO> trackerDTOList = new ArrayList<>();

        for (WellnessPlanTask task : tasksForToday) {
            Tracker tracker = trackerDao.findByWellnessPlanAssignIdAndWellnessPlanTaskId(wellnessPlanAssign.getId(),task.getId());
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

        // Return the full DTO
        return new PatientDashboardDto(doctorDto, wellnessPlanDto, trackerDTOList);
    }

    @Override
    public RequestDto createPlanRequest(CreateRequestDto requestDto) {
        Patient patient = patientDao.findById(requestDto.getPatientId())
                .orElseThrow(() -> new EntityNotFoundException("No patient with ID: " + requestDto.getPatientId()));
        Request newRequest = Request.builder()
                .requestDescription(requestDto.getRequestDescription())
                .category(requestDto.getCategory())
                .isAccepted(false)
                .patient(patient)
                .build();
        Request savedRequest = requestDao.save(newRequest);
        notificationService.createPatientNotification(patient.getId(),"New request created.");
        return RequestDto.builder()
                .patientId(savedRequest.getPatient().getId())
                .isAccepted(savedRequest.isAccepted())
                .requestDescription(savedRequest.getRequestDescription())
                .category(savedRequest.getCategory())
                .id(savedRequest.getId())
                .build();
    }
}

