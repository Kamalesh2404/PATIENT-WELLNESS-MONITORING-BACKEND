package com.cts.pwms_Backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Tracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @OneToOne
    @JoinColumn(name = "task_id")
    private WellnessPlanTask wellnessPlanTask;

    @OneToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private boolean isCompleted;

}