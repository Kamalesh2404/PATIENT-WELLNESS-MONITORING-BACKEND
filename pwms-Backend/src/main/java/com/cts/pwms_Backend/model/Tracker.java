package com.cts.pwms_Backend.model;

import com.cts.pwms_Backend.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.mapping.ToOne;
@Getter
@Setter
@Entity
public class Tracker extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    private TaskStatus taskStatus;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_task_id")
    private WellnessPlanTask wellnessPlanTask;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_assign_id")
    @JsonIgnore
    private WellnessPlanAssign wellnessPlanAssign;


    public void setStatus(TaskStatus newStatus) {
        this.taskStatus = newStatus;
    }


}