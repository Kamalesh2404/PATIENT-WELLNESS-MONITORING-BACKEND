package com.cts.pwms_Backend.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class WellnessPlanAssign {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private int planId;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_id")
    private WellnessPlan wellnessPlan;

    @ManyToOne
    @JoinColumn(name="doctor_id")
    private Doctor doctor;
    private LocalDate assignedDate;
}
