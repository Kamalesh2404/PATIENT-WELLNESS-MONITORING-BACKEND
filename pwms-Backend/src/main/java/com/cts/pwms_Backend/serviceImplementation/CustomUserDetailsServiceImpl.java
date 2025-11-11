package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.config.CustomUserDetails;
import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.exception.UsernameNotFoundException;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.CustomUserDetailsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CustomUserDetailsServiceImpl implements CustomUserDetailsService {

    @Autowired
    private DoctorDao doctorDao;

    @Autowired
    private PatientDao patientDao;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("loadUserByUsername called username={}", username);

        long mobile;
        try {
            mobile = Long.parseLong(username);
        } catch (NumberFormatException ex) {
            log.warn("loadUserByUsername invalid format username={}", username);
            throw new UsernameNotFoundException("Invalid mobile format: " + username);
        }

        var doctorOpt = doctorDao.findByMobile(mobile);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            log.info("loadUserByUsername doctor found id={} mobile={}", doctor.getId(), mobile);
            return new CustomUserDetails(doctor.getMobile().toString(), doctor.getPassword(), "ROLE_DOCTOR");
        }

        var patientOpt = patientDao.findByMobile(mobile);
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            log.info("loadUserByUsername patient found id={} mobile={}", patient.getId(), mobile);
            return new CustomUserDetails(patient.getMobile().toString(), patient.getPassword(), "ROLE_PATIENT");
        }

        log.warn("loadUserByUsername user not found mobile={}", mobile);
        throw new UsernameNotFoundException("User not found with mobile: " + mobile);
    }
}
