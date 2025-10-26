package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.dto.TaskStatusRequestDto;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.serviceImplementation.TrackerServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/task")
public class TaskStatusController {

    @Autowired
    private TrackerServiceImpl trackerService;

    @GetMapping("/assignment-status/{assignId}")
    public List<TaskStatusResponseDto> getTaskStatusesForAssignment(@PathVariable int assignId) {

        return trackerService.getTaskStatusesForAssignment(assignId);
    }








}







