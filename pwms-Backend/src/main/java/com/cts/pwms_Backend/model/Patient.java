package com.cts.pwms_Backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;

    private String fname;
    private String lname;
    private int age;
    private String mobile;
    private String password;
    private String medicalHistory;
    private String doctor_id;
    private String wellnessPlan_id;
    private String tracker_id;

}
