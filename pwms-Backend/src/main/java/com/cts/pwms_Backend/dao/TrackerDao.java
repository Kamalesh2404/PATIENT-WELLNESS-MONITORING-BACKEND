package com.cts.pwms_Backend.dao;
import com.cts.pwms_Backend.model.Tracker;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackerDao extends JpaRepository<Tracker, Integer> {

}