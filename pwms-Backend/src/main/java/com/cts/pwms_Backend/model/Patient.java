package com.cts.pwms_Backend.model;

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
public class Patient {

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
    private List<Request> request;

    @OneToMany(mappedBy="patient",cascade=CascadeType.ALL)
    private List<PatientNotification> patientNotification;

//     @OneToOne
//     @JoinColumn(name = "tracker_id", referencedColumnName = "id")
//     private Tracker tracker;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    private List<WellnessPlanAssign> wellnessPlanAssign;

    @OneToMany(mappedBy="patient", cascade=CascadeType.ALL)
   private List<Tracker> trackers;
}