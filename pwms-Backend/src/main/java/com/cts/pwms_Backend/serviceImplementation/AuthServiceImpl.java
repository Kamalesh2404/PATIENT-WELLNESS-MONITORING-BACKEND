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
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class AuthServiceImpl implements AuthService {


    private final DoctorDao doctorDao;
    private final PatientDao patientDao;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public List<Doctor> getAllDoctors() {

        log.debug("getAllDoctors called");
        List<Doctor> list = doctorDao.findAll();
        log.info("getAllDoctors success count={}", list.size());
        return list;
    }

    public List<Patient> getAllPatientDetails() {

        log.debug("getAllPatientDetails called");
        List<Patient> list = patientDao.findAll();
        log.info("getAllPatientDetails success count={}", list.size());
        return list;
    }

    @Override
    public DoctorSignUpResponseDto registerDoctor(DoctorSignUpRequestDto req) {
        log.debug("registerDoctor called mobile={}", req.mobile());
        if (patientDao.findByMobile(req.mobile()).isPresent()){
            log.warn("registerDoctor duplicate mobile exists as patient mobile={}", req.mobile());
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a patient");
        }

        if (doctorDao.findByMobile(req.mobile()).isPresent()){
            log.warn("registerDoctor duplicate mobile exists as doctor mobile={}", req.mobile());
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

        log.info("registerDoctor success doctorId={}", savedDoctor.getId());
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
            log.warn("loginDoctor invalid mobile mobile={}", request.mobile());
            throw new InvalidCredentialsException("Invalid Mobile");
        } else if (!passwordEncoder.matches(request.password(), doctorOpt.get().getPassword())) {
            log.warn("loginDoctor invalid password mobile={}", request.mobile());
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

        log.info("loginDoctor success doctorId={}", doctor.getId());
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

        log.debug("registerPatient called mobile={}", requests.mobile());
        if (patientDao.findByMobile(requests.mobile()).isPresent()){
            log.warn("registerPatient duplicate mobile exists as patient mobile={}", requests.mobile());
            throw new MobileNumberAlreadyExistException("Mobile number already exists as a patient");
        }

        if (doctorDao.findByMobile(requests.mobile()).isPresent()){
            log.warn("registerPatient duplicate mobile exists as doctor mobile={}", requests.mobile());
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

        log.info("registerPatient success patientId={}", savePatient.getId());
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
        log.debug("loginPatient attempt mobile={}", request.mobile());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.mobile().toString(),
                        request.password()
                )
        );
        Optional<Patient> patientOpt = patientDao.findByMobile(request.mobile());

        if (patientOpt.isEmpty()) {
            log.warn("loginPatient invalid mobile mobile={}", request.mobile());
            throw new InvalidCredentialsException("Invalid Mobile");
        } else if (!passwordEncoder.matches(request.password(), patientOpt.get().getPassword())) {
            log.warn("loginPatient invalid password mobile={}", request.mobile());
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

        log.info("loginPatient success patientId={}", patient.getId());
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
        log.debug("changePassword called isDoctor={} mobile={}",
                passwordChangeRequestDto.isDoctor(), passwordChangeRequestDto.mobile());
        String newPasswordEncoded = passwordEncoder.encode(passwordChangeRequestDto.newPassword());
        if (passwordChangeRequestDto.isDoctor()) {
            Doctor doctor = doctorDao.findByMobile(passwordChangeRequestDto.mobile())
                    .orElseThrow(() -> new EntityNotFoundException("Doctor not found with mobile: " + passwordChangeRequestDto.mobile()));
            doctor.setPassword(newPasswordEncoded);
            doctorDao.save(doctor);
        } else {
            Patient patient = patientDao.findByMobile(passwordChangeRequestDto.mobile())
                    .orElseThrow(() -> new EntityNotFoundException("Patient not found with mobile: " + passwordChangeRequestDto.mobile()));
            patient.setPassword(newPasswordEncoded);
            patientDao.save(patient);
        }
        log.info("changePassword success isDoctor={} mobile={}",
                passwordChangeRequestDto.isDoctor(), passwordChangeRequestDto.mobile());
        return "Password changed successfully";
    }
}
