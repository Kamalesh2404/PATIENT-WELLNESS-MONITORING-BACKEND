package com.cts.pwms_Backend.service;


import com.cts.pwms_Backend.dto.PatientDto;

public interface PatientService {
    PatientDto editProfile(int id, String s);
}
