package com.cts.pwms_Backend.dao;
import com.cts.pwms_Backend.model.Tracker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
 public interface TrackerDao extends JpaRepository<Tracker, Integer> {
    Tracker findByWellnessPlanAssignIdAndWellnessPlanTaskId(int assignId, int taskId);

    List<Tracker> findByWellnessPlanAssign_Patient_Id(int patientId);

    Optional<Tracker> findById(int trackerId);

    Tracker findByWellnessPlanTaskId(Integer id);

    void deleteByWellnessPlanAssignId(int assignId);
}