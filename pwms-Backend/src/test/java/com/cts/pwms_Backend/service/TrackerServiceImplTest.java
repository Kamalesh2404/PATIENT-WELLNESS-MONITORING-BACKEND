package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.dao.TrackerDao;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.Tracker;
import com.cts.pwms_Backend.serviceImplementation.TrackerServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrackerServiceImplTest {

    @Mock
    private TrackerDao trackerDao;

    @InjectMocks
    private TrackerServiceImpl trackerService;

    @Test
    @DisplayName("updateTrackerStatus - success updates status, saves and returns message")
    void testUpdateTrackerStatus_success() {
        int trackerId = 1;
        TaskStatus newStatus = TaskStatus.Completed;

        Tracker tracker = mock(Tracker.class);
        when(trackerDao.findById(trackerId)).thenReturn(Optional.of(tracker));
        when(trackerDao.save(tracker)).thenReturn(tracker);
        // optional: stub getTaskStatus if needed by other logic
        when(tracker.getTaskStatus()).thenReturn(newStatus);

        TaskStatusResponseDto resp = trackerService.updateTrackerStatus(trackerId, newStatus);

        assertNotNull(resp);
        assertEquals("Task status updated successfully to " + newStatus, resp.message());
        verify(tracker).setStatus(newStatus);
        verify(trackerDao).save(tracker);
        verify(trackerDao).findById(trackerId);
    }

    @Test
    @DisplayName("updateTrackerStatus - tracker not found throws EntityNotFoundException")
    void testUpdateTrackerStatus_notFound_throws() {
        int trackerId = 42;
        TaskStatus newStatus = TaskStatus.Not_Started;

        when(trackerDao.findById(trackerId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> trackerService.updateTrackerStatus(trackerId, newStatus));

        // ensure no save attempted
        verify(trackerDao, never()).save(any());
        verify(trackerDao).findById(trackerId);
        assertNotNull(ex.getMessage());
    }
}
