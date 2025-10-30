package com.cts.pwms_Backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class WellnessPlan extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String planName;

    private int days; //total number of days

    @OneToMany(mappedBy = "wellnessPlan")
    private List<WellnessPlanTask> wellnessPlanTasks;

    @OneToMany(mappedBy = "wellnessPlan")
    @JsonIgnore
    private List<WellnessPlanAssign> wellnessPlanAssigns;
}
