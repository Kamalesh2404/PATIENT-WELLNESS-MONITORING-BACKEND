package com.cts.pwms_Backend.model;

import com.cts.pwms_Backend.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.mapping.ToOne;

@Entity
@Getter
@Setter
public class Tracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    private TaskStatus taskStatus;

    private String message;


    @ManyToOne
    @JoinColumn(name = "wellness_plan_task_id")
    private WellnessPlanTask wellnessPlanTask;
  

// <<<<<<< api-Patient_Monitoring
//     @OneToOne(mappedBy = "tracker")
// =======
    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;



}