package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.model.Doctor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {
    @Autowired

    public List<Doctor> getAllDoctors() {
//        return doctorRepo.findAll();
        return List.of();
    }
}