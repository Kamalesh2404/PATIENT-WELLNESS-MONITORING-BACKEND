package com.cts.pwms_Backend.model;

import com.cts.pwms_Backend.enums.Category;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Doctor {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int id;

    private String fname;
    private String lname;
    private int totalExperience;
    private Long mobile;
    private String password;

    @Enumerated(EnumType.STRING)
    private Category department;

    @OneToMany(mappedBy="doctor",cascade=CascadeType.ALL)
    private List<Patient> patient;

    @OneToMany(mappedBy="doctor",cascade=CascadeType.ALL)
    private List<DoctorNotification> doctorNotification;

    @OneToMany(mappedBy = "doctor",cascade = CascadeType.ALL )
    private List<WellnessPlanAssign> wellnessPlanAssign;
}