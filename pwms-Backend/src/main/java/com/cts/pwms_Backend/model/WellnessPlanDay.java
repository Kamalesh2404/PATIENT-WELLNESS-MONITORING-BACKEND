package com.cts.pwms_Backend.model;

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
