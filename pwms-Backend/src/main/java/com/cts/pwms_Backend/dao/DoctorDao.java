package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorDao extends JpaRepository<Doctor, Integer> {
    Doctor findByMobile(String mobile);
}
