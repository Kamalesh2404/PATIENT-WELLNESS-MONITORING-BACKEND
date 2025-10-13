package com.cts.pwms_Backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
@Entity
@Table(name="patient")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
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
    private List<Request> request;

    @OneToMany(mappedBy="patient",cascade=CascadeType.ALL)
    private List<PatientNotification> patientNotification;

    @ManyToOne
    @JoinColumn(name = "planName")
    private WellnessPlan wellnessPlan;

    @ManyToOne
    @JoinColumn(name = "tracker_id")
    private Tracker tracker;

}
