package com.cts.pwms_Backend.service;

import com.cts.pwms_Backend.config.JwtService;
import com.cts.pwms_Backend.dao.DoctorDao;
import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dto.*;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.exception.InvalidCredentialsException;
import com.cts.pwms_Backend.exception.MobileNumberAlreadyExistException;
import com.cts.pwms_Backend.model.Doctor;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.serviceImplementation.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private DoctorDao doctorDao;

    @Mock
    private PatientDao patientDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Captor
    private ArgumentCaptor<Doctor> doctorCaptor;

    @Captor
    private ArgumentCaptor<Patient> patientCaptor;

    @BeforeEach
    void setup() {
        // no-op, leave for clarity
    }

    @Test
    @DisplayName("getAllDoctors returns list from dao")
    void testGetAllDoctors() {
        Doctor d1 = mock(Doctor.class);
        Doctor d2 = mock(Doctor.class);

        when(doctorDao.findAll()).thenReturn(List.of(d1, d2));

        List<Doctor> result = authService.getAllDoctors();

        assertEquals(2, result.size());
        verify(doctorDao).findAll();
    }

    @Test
    @DisplayName("getAllPatientDetails returns list from dao")
    void testGetAllPatientDetails() {
        Patient p1 = mock(Patient.class);
        when(patientDao.findAll()).thenReturn(List.of(p1));

        List<Patient> result = authService.getAllPatientDetails();

        assertEquals(1, result.size());
        verify(patientDao).findAll();
    }

    @Test
    @DisplayName("registerDoctor success")
    void testRegisterDoctor_success() {
        Long mobile = 9876543210L;
        String rawPwd = "Password1!";
        String encoded = "encodedPwd";

        DoctorSignUpRequestDto req = new DoctorSignUpRequestDto("John", "Doe", 5, mobile, rawPwd, null);

        when(patientDao.findByMobile(mobile)).thenReturn(Optional.empty());
        when(doctorDao.findByMobile(mobile)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPwd)).thenReturn(encoded);

        // returned saved doctor (mock) with getters used by response DTO
        Doctor saved = mock(Doctor.class);
        when(saved.getId()).thenReturn(1);
        when(saved.getFname()).thenReturn("John");
        when(saved.getLname()).thenReturn("Doe");
        when(saved.getTotalExperience()).thenReturn(5);
        when(saved.getDepartment()).thenReturn(null);
        when(saved.getMobile()).thenReturn(mobile);

        when(doctorDao.save(any(Doctor.class))).thenReturn(saved);

        DoctorSignUpResponseDto resp = authService.registerDoctor(req);

        assertEquals(1, resp.doctorId());
        assertEquals("John", resp.fname());
        assertEquals(mobile, resp.mobile());
        verify(doctorDao).save(doctorCaptor.capture());
        assertEquals(encoded, doctorCaptor.getValue().getPassword());
    }

    @Test
    @DisplayName("registerDoctor throws when mobile already exists as patient")
    void testRegisterDoctor_mobileExistsAsPatient() {
        Long mobile = 1111111111L;
        DoctorSignUpRequestDto req = new DoctorSignUpRequestDto("A", "B", 1, mobile, "Pwd1!", null);

        when(patientDao.findByMobile(mobile)).thenReturn(Optional.of(mock(Patient.class)));

        assertThrows(MobileNumberAlreadyExistException.class, () -> authService.registerDoctor(req));
        verify(doctorDao, never()).save(any());
    }

    @Test
    @DisplayName("loginDoctor success returns token and details")
    void testLoginDoctor_success() {
        Long mobile = 9999999999L;
        String rawPwd = "Password1!";
        DoctorLoginRequestDto req = new DoctorLoginRequestDto(mobile, rawPwd);

        Doctor doctor = mock(Doctor.class);
        when(doctor.getId()).thenReturn(10);
        when(doctor.getMobile()).thenReturn(mobile);
        when(doctor.getPassword()).thenReturn("dbEncoded");
        when(doctor.getFname()).thenReturn("F");
        when(doctor.getLname()).thenReturn("L");
        when(doctor.getTotalExperience()).thenReturn(7);
        when(doctor.getDepartment()).thenReturn(null);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(org.springframework.security.core.Authentication.class));
        when(doctorDao.findByMobile(mobile)).thenReturn(Optional.of(doctor));
        when(passwordEncoder.matches(rawPwd, "dbEncoded")).thenReturn(true);
        when(jwtService.generateToken(anyMap(), any())).thenReturn("jwt-token");

        DoctorLoginResponseDto resp = authService.loginDoctor(req);

        assertEquals(10, resp.doctorId());
        assertEquals("jwt-token", resp.token());
    }

    @Test
    @DisplayName("loginDoctor throws InvalidCredentialsException when mobile not found")
    void testLoginDoctor_mobileNotFound() {
        Long mobile = 2222222222L;
        DoctorLoginRequestDto req = new DoctorLoginRequestDto(mobile, "Password1!");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(org.springframework.security.core.Authentication.class));
        when(doctorDao.findByMobile(mobile)).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.loginDoctor(req));
    }

    @Test
    @DisplayName("loginDoctor throws InvalidCredentialsException when password does not match")
    void testLoginDoctor_invalidPassword() {
        Long mobile = 3333333333L;
        String rawPwd = "WrongPwd1!";
        DoctorLoginRequestDto req = new DoctorLoginRequestDto(mobile, rawPwd);

        Doctor doctor = mock(Doctor.class);
        when(doctor.getPassword()).thenReturn("dbEncoded");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(org.springframework.security.core.Authentication.class));
        when(doctorDao.findByMobile(mobile)).thenReturn(Optional.of(doctor));
        when(passwordEncoder.matches(rawPwd, "dbEncoded")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.loginDoctor(req));
    }

    @Test
    @DisplayName("registerPatient success")
    void testRegisterPatient_success() {
        Long mobile = 7777777777L;
        String rawPwd = "Password1!";
        PatientSignUpRequestDto req = new PatientSignUpRequestDto("Pfirst", "Plast", 30, mobile, rawPwd, "none");

        when(patientDao.findByMobile(mobile)).thenReturn(Optional.empty());
        when(doctorDao.findByMobile(mobile)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPwd)).thenReturn("encodedPwd");

        Patient saved = mock(Patient.class);
        when(saved.getId()).thenReturn(5);
        when(saved.getFname()).thenReturn("Pfirst");
        when(saved.getLname()).thenReturn("Plast");
        when(saved.getAge()).thenReturn(30);
        when(saved.getMobile()).thenReturn(mobile);
        when(saved.getMedicalHistory()).thenReturn("none");

        when(patientDao.save(any(Patient.class))).thenReturn(saved);

        PatientSignUpResponseDto resp = authService.registerPatient(req);

        assertEquals(5, resp.patientId());
        assertEquals(mobile, resp.mobile());
        verify(patientDao).save(patientCaptor.capture());
        assertEquals("encodedPwd", patientCaptor.getValue().getPassword());
    }

    @Test
    @DisplayName("loginPatient success")
    void testLoginPatient_success() {
        Long mobile = 8888888888L;
        String rawPwd = "Password1!";
        PatientLoginRequestDto req = new PatientLoginRequestDto(mobile, rawPwd);

        Patient patient = mock(Patient.class);
        when(patient.getId()).thenReturn(20);
        when(patient.getMobile()).thenReturn(mobile);
        when(patient.getPassword()).thenReturn("dbEncoded");
        when(patient.getFname()).thenReturn("PF");
        when(patient.getLname()).thenReturn("PL");
        when(patient.getAge()).thenReturn(40);
        when(patient.getMedicalHistory()).thenReturn("mh");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(org.springframework.security.core.Authentication.class));
        when(patientDao.findByMobile(mobile)).thenReturn(Optional.of(patient));
        when(passwordEncoder.matches(rawPwd, "dbEncoded")).thenReturn(true);
        when(jwtService.generateToken(anyMap(), any())).thenReturn("ptoken");

        PatientLoginResponseDto resp = authService.loginPatient(req);

        assertEquals(20, resp.patientId());
        assertEquals("ptoken", resp.token());
    }

    @Test
    @DisplayName("changePassword for doctor updates password")
    void testChangePassword_doctorSuccess() {
        Long mobile = 6666666666L;
        ChangePasswordRequestDto req = new ChangePasswordRequestDto(mobile, true, "NewPwd1!");

        when(passwordEncoder.encode("NewPwd1!")).thenReturn("encodedNew");
        Doctor doctor = mock(Doctor.class);
        when(doctorDao.findByMobile(mobile)).thenReturn(Optional.of(doctor));

        String resp = authService.changePassword(req);

        assertEquals("Password changed successfully", resp);
        verify(doctor).setPassword("encodedNew");
        verify(doctorDao).save(doctor);
    }

    @Test
    @DisplayName("changePassword for patient updates password")
    void testChangePassword_patientSuccess() {
        Long mobile = 5555555555L;
        ChangePasswordRequestDto req = new ChangePasswordRequestDto(mobile, false, "NewPwd1!");

        when(passwordEncoder.encode("NewPwd1!")).thenReturn("encodedNew");
        Patient patient = mock(Patient.class);
        when(patientDao.findByMobile(mobile)).thenReturn(Optional.of(patient));

        String resp = authService.changePassword(req);

        assertEquals("Password changed successfully", resp);
        verify(patient).setPassword("encodedNew");
        verify(patientDao).save(patient);
    }

    @Test
    @DisplayName("changePassword throws when doctor not found")
    void testChangePassword_doctorNotFound() {
        Long mobile = 4444444444L;
        ChangePasswordRequestDto req = new ChangePasswordRequestDto(mobile, true, "NewPwd1!");
        when(passwordEncoder.encode("NewPwd1!")).thenReturn("x");
        when(doctorDao.findByMobile(mobile)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> authService.changePassword(req));
    }
}
