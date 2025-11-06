// java
package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.config.JwtAuthenticationFilter;
import com.cts.pwms_Backend.config.JwtService;
import com.cts.pwms_Backend.dto.TaskStatusRequestDto;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.service.TrackerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskStatusController.class)
@AutoConfigureMockMvc(addFilters = false)
class TaskStatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TrackerService trackerService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @DisplayName("PATCH /api/v1/task/update-status/{trackerId} - mark Not_Started -> Completed returns 200")
    void updateStatus_fromNotStarted_toCompleted() throws Exception {
        int trackerId = 1;
        TaskStatusRequestDto req = new TaskStatusRequestDto(TaskStatus.Completed);
        String expectedMessage = "Task status updated successfully to " + TaskStatus.Completed;

        when(trackerService.updateTrackerStatus(eq(trackerId), eq(TaskStatus.Completed)))
                .thenReturn(new TaskStatusResponseDto(expectedMessage));

        mockMvc.perform(patch("/api/v1/task/update-status/{trackerId}", trackerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(expectedMessage));

        verify(trackerService, times(1)).updateTrackerStatus(eq(trackerId), eq(TaskStatus.Completed));
        verifyNoMoreInteractions(trackerService);
    }

    @Test
    @DisplayName("PATCH /api/v1/task/update-status/{trackerId} - mark Not_Started -> Not_Completed returns 200")
    void updateStatus_fromNotStarted_toNotCompleted() throws Exception {
        int trackerId = 2;
        TaskStatusRequestDto req = new TaskStatusRequestDto(TaskStatus.Not_Completed);
        String expectedMessage = "Task status updated successfully to " + TaskStatus.Not_Completed;

        when(trackerService.updateTrackerStatus(eq(trackerId), eq(TaskStatus.Not_Completed)))
                .thenReturn(new TaskStatusResponseDto(expectedMessage));

        mockMvc.perform(patch("/api/v1/task/update-status/{trackerId}", trackerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(expectedMessage));

        verify(trackerService, times(1)).updateTrackerStatus(eq(trackerId), eq(TaskStatus.Not_Completed));
        verifyNoMoreInteractions(trackerService);
    }

    @Test
    @DisplayName("PATCH /api/v1/task/update-status/{trackerId} - tracker not found returns 404")
    void updateStatus_notFound() throws Exception {
        int trackerId = 999;
        TaskStatusRequestDto req = new TaskStatusRequestDto(TaskStatus.Not_Started);

        when(trackerService.updateTrackerStatus(eq(trackerId), eq(TaskStatus.Not_Started)))
                .thenThrow(new EntityNotFoundException("Tracker not found"));

        mockMvc.perform(patch("/api/v1/task/update-status/{trackerId}", trackerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());

        verify(trackerService, times(1)).updateTrackerStatus(eq(trackerId), eq(TaskStatus.Not_Started));
        verifyNoMoreInteractions(trackerService);
    }
}
