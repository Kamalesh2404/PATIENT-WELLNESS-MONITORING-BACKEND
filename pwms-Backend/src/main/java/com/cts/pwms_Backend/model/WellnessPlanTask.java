package com.cts.pwms_Backend.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class WellnessPlanTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String taskName;
//    private String description;

    private int dayNumber;

    private int taskNumber;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_id")
    private WellnessPlan wellnessPlan;
}
