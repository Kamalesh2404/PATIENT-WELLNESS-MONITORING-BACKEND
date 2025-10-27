package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoctorDao extends JpaRepository<Doctor, Integer> {
    Optional<Doctor> findByMobileAndPassword(Long mobile, String password);
    Optional<Doctor> findByMobile(Long mobile);

//    Doctor findByMobile(Long mobile);
}
