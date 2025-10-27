package com.cts.pwms_Backend.model;

import com.cts.pwms_Backend.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class WellnessPlanTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String taskName;


    @Enumerated(EnumType.STRING)
    private TaskStatus status;


    private int dayNumber;

    private int taskNumber;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_id")
    @JsonIgnore
    private WellnessPlan wellnessPlan;


}
