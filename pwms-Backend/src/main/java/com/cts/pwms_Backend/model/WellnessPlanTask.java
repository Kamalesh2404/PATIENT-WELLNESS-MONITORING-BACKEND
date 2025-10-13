package com.cts.pwms_Backend.model;

@Entity
public class WellnessPlanTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String taskName;
    private String description;
    private boolean isCompleted;

    @ManyToOne
    @JoinColumn(name = "wellness_plan_day_id")
    private WellnessPlanDay wellnessPlanDay;
}
