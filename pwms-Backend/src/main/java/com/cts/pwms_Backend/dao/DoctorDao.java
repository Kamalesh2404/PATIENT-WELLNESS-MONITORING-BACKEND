package com.cts.pwms_Backend.dao;

import com.cts.pwms_Backend.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DoctorDao extends JpaRepository<Doctor, Integer> {
    Optional<Doctor> findByMobileAndPassword(Long mobile, String password);
    Optional<Doctor> findByMobile(Long mobile);

    @Query("SELECT d FROM Doctor d WHERE d.mobile=:mobile")
    Optional<Doctor> findByMobile(@Param("mobile") Long mobile);


//    Doctor findByMobile(Long mobile);
}
