package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.TaskStatusRequestDto;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.model.Tracker;

import java.util.List;

public interface TrackerService {
    List<Tracker> getAllTrackers();
    List<Tracker> getTrackersByPatientId(int patientId);

    List<TaskStatusResponseDto> getTaskStatusesForAssignment(int assignId);









}
