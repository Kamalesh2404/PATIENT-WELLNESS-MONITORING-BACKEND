package com.cts.pwms_Backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PatientNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;


    private String description;
    private boolean isSeen;

    @ManyToOne
    @JoinColumn(name="patient_id")
    private Patient patient;


}
