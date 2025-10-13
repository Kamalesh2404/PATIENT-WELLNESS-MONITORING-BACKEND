package com.cts.pwms_Backend.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class WellnessPlanDay {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int dayNumber;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_id")
    private WellnessPlan wellnessPlan;

    @OneToMany(mappedBy = "wellnessPlanDay", cascade = CascadeType.ALL)
    private List<WellnessPlanTask> tasks;
}
