package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.TaskStatusRequestDto;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.service.TrackerService;

import jakarta.validation.Valid;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for task status update endpoints for patient wellness plan tasks.
 * <p>
 * Handles API requests for updating the status of tasks in a wellness plan.
 * </p>
 *
 * @author Kusuma Kumari Konduru
 */
@RestController
@RequestMapping("/api/v1/task")
@Slf4j
public class TaskStatusController {

    @Autowired
    private TrackerService trackerService;

    /**
     * Updates the status of a tracker (task) for a given tracker ID.
     *
     * @param trackerId the ID of the tracker
     * @param taskStatusRequestDto the status update request payload
     * @return TaskStatusResponseDto containing the updated status
     */
    @PatchMapping("/update-status/{trackerId}")
    public ResponseEntity<TaskStatusResponseDto> updateStatus(@PathVariable int trackerId, @Valid @RequestBody TaskStatusRequestDto taskStatusRequestDto) {


        log.debug("updateStatus called trackerId={} requestedStatus={}", trackerId, taskStatusRequestDto.taskStatus());

        TaskStatusResponseDto response = trackerService.updateTrackerStatus(trackerId, taskStatusRequestDto.taskStatus());

        if (response == null) {
            log.warn("updateStatus null response trackerId={} requestedStatus={}", trackerId, taskStatusRequestDto.taskStatus());
        } else {
            log.info("updateStatus success trackerId={} requestedStatus={} message='{}'",
                    trackerId,
                    taskStatusRequestDto.taskStatus(),
                    response.message());
        }

        return ResponseEntity.ok(response);
    }
}
