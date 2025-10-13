package com.cts.pwms_Backend.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Doctor {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int id;

    private String fname;

    private String lname;
    private int totalExperience;
    private Long mobile;
    private String password;
    private String department;

    @OneToMany(mappedBy="doctor",cascade=CascadeType.ALL)
    private List<Patient> patient;

    @OneToMany(mappedBy="doctor",cascade=CascadeType.ALL)
    private List<DoctorNotification> doctorNotification;






}
