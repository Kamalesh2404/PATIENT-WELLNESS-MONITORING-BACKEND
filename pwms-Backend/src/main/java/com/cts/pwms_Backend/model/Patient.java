package com.cts.pwms_Backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Period;
import java.util.List;
@Entity
@Table(name="patient")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String fname;
    private String lname;
    private int age;
    private Long mobile;
    private String password;
    private String medicalHistory;

    @ManyToOne
    @JoinColumn(name="doctor_id")
    private Doctor doctor;

    @OneToMany(mappedBy="patient", cascade=CascadeType.ALL)
    private List<Request> requests;

    @OneToMany(mappedBy="patient",cascade=CascadeType.ALL)
    @JsonIgnore
    private List<PatientNotification> patientNotifications;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    private List<WellnessPlanAssign> wellnessPlanAssigns;
}