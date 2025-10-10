package com.cts.pwms_Backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String fname;
    private String lname;
    private int age;
    private String mobile;
    private String password;
    private String medicalHistory;

//    @ManyToOne
//    @JoinColumn(name = "doctor_id")
//    private Doctor doctor;
//
//    @ManyToOne
//    @JoinColumn(name = "wellnessPlan_id")
//    private WellnessPlan wellnessPlan;
//
//    @ManyToOne
//    @JoinColumn(name = "tracker_id")
//    private Tracker tracker;

}
