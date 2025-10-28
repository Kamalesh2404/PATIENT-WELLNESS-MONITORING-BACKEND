package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.TrackerDao;
import com.cts.pwms_Backend.dao.WellnessPlanAssignDao;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.enums.ErrorConstant;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.Tracker;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.model.WellnessPlanTask;
import com.cts.pwms_Backend.service.TrackerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TrackerServiceImpl implements TrackerService {

    @Autowired
    private TrackerDao trackerDao;

    @Autowired
    private WellnessPlanAssignDao wellnessPlanAssignDao;

    @Override
    public List<Tracker> getAllTrackers() {

        return trackerDao.findAll();
    }

    @Override
    public List<Tracker> getTrackersByPatientId(int patientId) {

        return trackerDao.findByWellnessPlanAssign_Patient_Id(patientId);
    }

    @Override
    public List<TaskStatusResponseDto> getTaskStatusesForAssignment(int assignId) {

        WellnessPlanAssign assignment = wellnessPlanAssignDao.findById(assignId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorConstant.WELLNESSPLAN_ASSIGN_NOT_FOUND_EXCEPTION));

        int patientId = assignment.getPatient().getId();

        List<WellnessPlanTask> assignedTasks = assignment.getWellnessPlan().getWellnessPlanTasks();


        List<Tracker> patientTrackerRecords = trackerDao.findByWellnessPlanAssign_Patient_Id(patientId);


        Map<Integer, TaskStatus> statusMap = patientTrackerRecords.stream()
                .collect(Collectors.toMap(
                        tracker -> tracker.getWellnessPlanTask().getId(),
                        Tracker::getTaskStatus
                ));


        return assignedTasks.stream()
                .map(task -> {

                    TaskStatus status = statusMap.getOrDefault(
                            task.getId(),
                            TaskStatus.Not_Started
                    );

                    return new TaskStatusResponseDto(
                            task.getId(),
                            task.getTaskName(),
                            task.getDayNumber(),
                            status
                    );
                })
                .collect(Collectors.toList());
    }

   



}







