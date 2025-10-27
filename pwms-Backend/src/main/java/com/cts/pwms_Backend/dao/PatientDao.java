package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientDao extends JpaRepository<Patient, Integer> {
    Optional<Patient> findByMobileAndPassword(Long mobile, String password);

    Optional<Patient> findByMobile(Long mobile);


    List<Patient> findByDoctorId(int doctorId);
//    Patient findByMobile(Long mobile);

}