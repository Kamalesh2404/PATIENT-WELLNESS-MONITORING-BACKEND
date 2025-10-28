package com.cts.pwms_Backend.dao;
import com.cts.pwms_Backend.model.Tracker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
 public interface TrackerDao extends JpaRepository<Tracker, Integer> {

    List<Tracker> findByWellnessPlanAssign_Patient_Id(int patientId);
}