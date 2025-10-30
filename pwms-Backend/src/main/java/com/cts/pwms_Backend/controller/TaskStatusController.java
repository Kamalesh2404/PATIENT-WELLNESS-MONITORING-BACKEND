package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.ApiResponse;
import com.cts.pwms_Backend.dto.TaskStatusRequestDto;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;

import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.serviceImplementation.TrackerServiceImpl;

import com.cts.pwms_Backend.service.TrackerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/task")
public class TaskStatusController {

    @Autowired
    private TrackerService trackerService;


    @PatchMapping("/update-status/{trackerId}")
    public ResponseEntity<TaskStatusResponseDto> updateStatus(@PathVariable int trackerId,
            @RequestBody TaskStatusRequestDto taskStatusRequestDto) {
        TaskStatusResponseDto response = trackerService.updateTrackerStatus(trackerId, taskStatusRequestDto.taskStatus());

        return ResponseEntity.ok(response);
    }



}







