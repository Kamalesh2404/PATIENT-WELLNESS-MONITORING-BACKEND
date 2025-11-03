package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.*;
import com.cts.pwms_Backend.dto.*;

import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.*;
import com.cts.pwms_Backend.projection.DoctorSummary;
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


    public PatientDto editProfile(int id, String s) {

        Patient patient = patientDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No patient with id of " + id));

        patient.setMedicalHistory(s);
        Patient patient1 = patientDao.save(patient);
        return new PatientDto(
                patient1.getId(),
                patient1.getFname(),
                patient1.getLname(),
                patient1.getAge(),
                patient1.getMobile(),
                patient1.getMedicalHistory()
        );


    }

    public PatientDashboardDto getPatientDashboardDetails(int id) {

        Patient patient = patientDao.findById(id).orElseThrow(() -> new EntityNotFoundException("No patient founf with this ID " + id));
        WellnessPlanAssign wellnessPlanAssign = wellnessPlanAssignDao.findByPatientId(id);
        Doctor doctor = wellnessPlanAssign.getDoctor();
        DoctorDto doctorDto = new DoctorDto(doctor.getId(), doctor.getFname(), doctor.getLname(), doctor.getTotalExperience(), doctor.getMobile());

        // This part is good
        if (doctorDto.id() == 0) {
            return new PatientDashboardDto(null, null, null);
        }
        if (wellnessPlanAssign == null) {
            return new PatientDashboardDto(doctorDto, null, null);
        }

        WellnessPlan wellnessPlan = wellnessPlanAssign.getWellnessPlan();
        WellnessPlanDto wellnessPlanDto = wellnessPlanService.get2DArrayWellnessPlanById(wellnessPlan.getId());


        LocalDate date = wellnessPlanAssign.getAssignedDate();
        LocalDate today = LocalDate.now();
        long daysPassed = ChronoUnit.DAYS.between(date, today);
        long currentDayNumber = daysPassed + 1;


        List<WellnessPlanTask> tasksForToday = wellnessPlanTaskDao.findByWellnessPlanIdAndDayNumber(wellnessPlan.getId(), currentDayNumber);


        List<TrackerDTO> trackerDTOList = new ArrayList<>();


        for (WellnessPlanTask task : tasksForToday) {


            Tracker tracker = trackerDao.findByWellnessPlanTaskId(task.getId());

            TaskStatus taskStatus;


            if (tracker == null) {

                taskStatus = TaskStatus.Not_Started;
            } else {
                taskStatus = tracker.getTaskStatus();
            }

            TrackerDTO trackerDto = new TrackerDTO(
                    task.getId(),
                    task.getTaskName(),
                    task.getTaskNumber(),
                    taskStatus
            );
            trackerDTOList.add(trackerDto);
        }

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

        return RequestDto.builder()
                .patientId(savedRequest.getPatient().getId())
                .isAccepted(savedRequest.isAccepted())
                .requestDescription(savedRequest.getRequestDescription())
                .category(savedRequest.getCategory())
                .id(savedRequest.getId())
                .build();
    }
}

