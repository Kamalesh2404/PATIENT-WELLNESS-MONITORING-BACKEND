package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.TrackerDao;
import com.cts.pwms_Backend.dto.TaskStatusResponseDto;
import com.cts.pwms_Backend.enums.ErrorConstant;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.Tracker;
import com.cts.pwms_Backend.service.TrackerService;


import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Optional;

@Service
public class TrackerServiceImpl implements TrackerService {

    @Autowired
    private TrackerDao trackerDao;



    @Transactional
    public TaskStatusResponseDto updateTrackerStatus(int trackerId, TaskStatus newStatus) {


        Optional<Tracker> trackerOpt = trackerDao.findById(trackerId);

        if (trackerOpt.isEmpty()) {
            throw new EntityNotFoundException(ErrorConstant.TRACKER_NOT_FOUND_EXCEPTION);
        }

        Tracker tracker = trackerOpt.get();
        System.out.println(newStatus);
        tracker.setStatus(newStatus);
        Tracker updated = trackerDao.save(tracker);
        System.out.println(updated.getTaskStatus());



        return new TaskStatusResponseDto("Task status updated successfully to " + newStatus);
    }


}














   











