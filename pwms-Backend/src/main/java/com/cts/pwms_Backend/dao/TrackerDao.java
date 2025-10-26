package com.cts.pwms_Backend.dao;
import com.cts.pwms_Backend.model.Tracker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrackerDao extends JpaRepository<Tracker, Integer> {


    List<Tracker> findByPatientId(int patientId);


}


