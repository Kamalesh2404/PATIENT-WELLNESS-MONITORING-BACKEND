package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.config.CustomUserDetails;
import com.cts.pwms_Backend.config.JwtService;
import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.exception.InvalidCredentialsException;
import com.cts.pwms_Backend.exception.EntityNotFoundException;

import com.cts.pwms_Backend.exception.MobileNumberAlreadyExistException;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.service.AuthService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    @Autowired
    private DoctorDao doctorDao;
    @Autowired
    private PatientDao patientDao;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public List<Doctor> getAllDoctors() {

        return doctorDao.findAll();
    }

    public List<Doctor> getAllDoctorDetails() {

        return doctorDao.findAll();
    }

    public List<Patient> getAllPatient() {
        return patientDao.findAll();


    }

    public List<Patient> getAllPatientDetails() {

        return patientDao.findAll();
    }

    @Override

    public DoctorSignUpResponseDto registerDoctor(DoctorSignUpRequestDto req) {

        if (patientDao.findByMobile(req.mobile()).isPresent()){
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a patient");
        }

        if (doctorDao.findByMobile(req.mobile()).isPresent()){
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a doctor");
        }

        Doctor dt = Doctor.builder()
                .fname(req.fname())
                .lname(req.lname())
                .totalExperience(req.totalExperience())
                .department(req.department())
                .mobile(req.mobile())
                .password(passwordEncoder.encode(req.password()))
                .build();
        Doctor savedDoctor = doctorDao.save(dt);

        return DoctorSignUpResponseDto.builder()
                .doctorId(savedDoctor.getId())
                .fname(savedDoctor.getFname())
                .lname(savedDoctor.getLname())
                .totalExperience(savedDoctor.getTotalExperience())
                .department(savedDoctor.getDepartment())
                .mobile((savedDoctor.getMobile()))

                .build();

    }

    public DoctorLoginResponseDto loginDoctor(DoctorLoginRequestDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.mobile().toString(),
                        request.password()
                )
        );
        Optional<Doctor> doctorOpt = doctorDao.findByMobile(request.mobile());


        if (doctorOpt.isEmpty()) {
            throw new InvalidCredentialsException("Invalid Mobile");
        } else if (!passwordEncoder.matches(request.password(), doctorOpt.get().getPassword())) {
            throw new InvalidCredentialsException("Invalid Password");
        }


        doctorOpt.orElseThrow(() -> new EntityNotFoundException("Doctor not found with mobile: " + request.mobile()));

        Doctor doctor = doctorOpt.get();
        CustomUserDetails userDetails = new CustomUserDetails(
                doctor.getMobile().toString(),
                doctor.getPassword(),
                "ROLE_DOCTOR"
        );


        String jwtToken = jwtService.generateToken(Map.of("id", doctor.getId()), userDetails);


        return DoctorLoginResponseDto.builder()
                .doctorId(doctor.getId())
                .mobile(doctor.getMobile())
                .fname(doctor.getFname())
                .lname(doctor.getLname())
                .totalExperience(doctor.getTotalExperience())
                .department(doctor.getDepartment())
                .token(jwtToken)
                .build();
    }


    public PatientSignUpResponseDto registerPatient(PatientSignUpRequestDto requests) {

        if (patientDao.findByMobile(requests.mobile()).isPresent()){
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a patient");
        }

        if (doctorDao.findByMobile(requests.mobile()).isPresent()){
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a doctor");
        }

        Patient pt = Patient.builder()
                .fname(requests.fname())
                .lname(requests.lname())
                .age(requests.age())
                .mobile(requests.mobile())
                .password(passwordEncoder.encode(requests.password()))
                .medicalHistory(requests.medicalHistory())
                .build();
        Patient savePatient = patientDao.save(pt);

        return PatientSignUpResponseDto.builder()
                .patientId(savePatient.getId())
                .fname(savePatient.getFname())
                .lname(savePatient.getLname())
                .age(savePatient.getAge())
                .mobile(savePatient.getMobile())
                .medicalHistory(savePatient.getMedicalHistory())
                .build();
    }

    public PatientLoginResponseDto loginPatient(PatientLoginRequestDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.mobile().toString(),
                        request.password()
                )
        );
        Optional<Patient> patientOpt = patientDao.findByMobile(request.mobile());

        if (patientOpt.isEmpty()) {
            throw new InvalidCredentialsException("Invalid Mobile");
        } else if (!passwordEncoder.matches(request.password(), patientOpt.get().getPassword())) {
            throw new InvalidCredentialsException("Invalid Password");
        }


        patientOpt.orElseThrow(() -> new EntityNotFoundException("Patient not found with mobile: " + request.mobile()));

        Patient patient = patientOpt.get();
        CustomUserDetails userDetails = new CustomUserDetails(
                patient.getMobile().toString(),
                patient.getPassword(),
                "ROLE_PATIENT"
        );
        String jwtToken = jwtService.generateToken(Map.of("id", patient.getId()), userDetails);

        return PatientLoginResponseDto.builder()
                .patientId(patient.getId())
                .mobile(patient.getMobile())
                .fname(patient.getFname())
                .lname(patient.getLname())
                .age(patient.getAge())
                .medicalHistory(patient.getMedicalHistory())
                .token(jwtToken)
                .build();
    }


    @Override
    public String changePassword(ChangePasswordRequestDto passwordChangeRequestDto) {
        String newPasswordEncoded = passwordEncoder.encode(passwordChangeRequestDto.newPassword());
        if (passwordChangeRequestDto.isDoctor()) {
            Doctor doctor = doctorDao.findByMobile(passwordChangeRequestDto.mobile())
                    .orElseThrow(() -> new EntityNotFoundException("Doctor not found with mobile: " + passwordChangeRequestDto.mobile()));
            doctor.setPassword(newPasswordEncoded);
            doctorDao.save(doctor);
            return "Password changed successfully";
        } else {
            Patient patient = patientDao.findByMobile(passwordChangeRequestDto.mobile())
                    .orElseThrow(() -> new EntityNotFoundException("Patient not found with mobile: " + passwordChangeRequestDto.mobile()));
            patient.setPassword(newPasswordEncoded);
            patientDao.save(patient);
            return "Password changed successfully";
        }
    }
}
