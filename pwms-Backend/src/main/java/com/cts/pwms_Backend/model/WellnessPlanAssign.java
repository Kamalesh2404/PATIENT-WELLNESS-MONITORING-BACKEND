package com.cts.pwms_Backend.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class WellnessPlanAssign {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int planId;

    private int patientId;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_id")
    private WellnessPlan wellnessPlan;

    private LocalDate assignedDate;

}
