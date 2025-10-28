package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.config.CustomUserDetails;
import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.exception.UsernameNotFoundException;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsServiceImpl implements CustomUserDetailsService {

    @Autowired
    private DoctorDao doctorDao;

    @Autowired
    private PatientDao patientDao;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 'username' is the mobile number in your system
        long mobile = Long.parseLong(username);

        var doctorOpt = doctorDao.findByMobile(mobile);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            return new CustomUserDetails(doctor.getMobile().toString(), doctor.getPassword(), "ROLE_DOCTOR");
        }

        var patientOpt = patientDao.findByMobile(mobile);
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            return new CustomUserDetails(patient.getMobile().toString(), patient.getPassword(), "ROLE_PATIENT");
        }

        throw new UsernameNotFoundException("User not found with mobile: " + mobile);
    }

}
