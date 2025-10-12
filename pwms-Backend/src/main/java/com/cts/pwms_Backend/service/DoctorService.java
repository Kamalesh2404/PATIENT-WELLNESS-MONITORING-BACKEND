package com.cts.pwms_Backend.service;


import com.cts.pwms_Backend.dao.DoctorDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {
    @Autowired
    private DoctorDao doctorDao;

    public List<String> getAllDoctors() {
//        return doctorRepo.findAll();
        return List.of();
    }
}