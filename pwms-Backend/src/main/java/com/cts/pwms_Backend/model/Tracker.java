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
    private Integer id;

    @OneToOne
    @JoinColumn(name = "task_id")
    private WellnessPlanTask wellnessPlanTask;

    @OneToOne(mappedBy = "tracker")
    private Patient patient;

    private boolean isCompleted;

}