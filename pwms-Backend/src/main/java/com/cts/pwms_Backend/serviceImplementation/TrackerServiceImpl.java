package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.TrackerDao;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.enums.ErrorConstant;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.Tracker;
import com.cts.pwms_Backend.service.TrackerService;


import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Optional;

@Service
@Slf4j
public class TrackerServiceImpl implements TrackerService {

    @Autowired
    private TrackerDao trackerDao;


    @Transactional
    public TaskStatusResponseDto updateTrackerStatus(int trackerId, TaskStatus newStatus) {
        log.debug("updateTrackerStatus called trackerId={} newStatus={}", trackerId, newStatus);

        if (newStatus == null) {
            log.warn("updateTrackerStatus null newStatus trackerId={}", trackerId);
            throw new IllegalArgumentException("New status must not be null");
        }

        Optional<Tracker> trackerOpt = trackerDao.findById(trackerId);

        if (trackerOpt.isEmpty()) {
            log.warn("updateTrackerStatus tracker not found trackerId={}", trackerId);
            throw new EntityNotFoundException(ErrorConstant.TRACKER_NOT_FOUND_EXCEPTION);
        }

        Tracker tracker = trackerOpt.get();
//        System.out.println(newStatus);
        tracker.setStatus(newStatus);
        Tracker updated = trackerDao.save(tracker);
//        System.out.println(updated.getTaskStatus());

        log.info("updateTrackerStatus success trackerId={} finalStatus={}", trackerId, updated.getTaskStatus());
        return new TaskStatusResponseDto("Task status updated successfully to " + newStatus);
    }
}
