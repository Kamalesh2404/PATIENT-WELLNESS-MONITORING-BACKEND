package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.ApiResponse;
import com.cts.pwms_Backend.dto.TaskStatusRequestDto;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.serviceImplementation.TrackerServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/task")
public class TaskStatusController {

    @Autowired
    private TrackerServiceImpl trackerService;

    @GetMapping("/assignment-status/{assignId}")
    public ResponseEntity<ApiResponse<List<TaskStatusResponseDto>>> getTaskStatusesForAssignment(@PathVariable int assignId) {

        List<TaskStatusResponseDto> taskStatuses = trackerService.getTaskStatusesForAssignment(assignId);

        ApiResponse<List<TaskStatusResponseDto>> response = new ApiResponse<>(
                true,
                "Task Status Fetched Successfully",
                taskStatuses
        );

        return ResponseEntity.ok().body(response);
    }


}







