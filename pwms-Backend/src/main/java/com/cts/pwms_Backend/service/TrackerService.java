package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dto.TaskStatusRequestDto;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.model.Tracker;
import jakarta.transaction.Transactional;

import java.util.List;

public interface TrackerService {






    TaskStatusResponseDto updateTrackerStatus(int trackerId, TaskStatus newStatus);
}
