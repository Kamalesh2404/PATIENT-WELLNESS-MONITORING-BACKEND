package com.cts.pwms_Backend.model;

import com.cts.pwms_Backend.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class WellnessPlanTask extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String taskName;

    private int dayNumber;

    private int taskNumber;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_id")
    @JsonIgnore
    private WellnessPlan wellnessPlan;

    @OneToMany(mappedBy = "wellnessPlanTask", cascade = CascadeType.ALL)
    private List<Tracker> trackers;
}
