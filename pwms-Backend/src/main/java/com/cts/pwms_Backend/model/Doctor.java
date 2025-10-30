package com.cts.pwms_Backend.model;

import com.cts.pwms_Backend.enums.Category;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Doctor extends Auditable {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;

    private String fname;
    private String lname;
    private int totalExperience;
    private Long mobile;

    private String password;

    @Enumerated(EnumType.STRING)
    private Category department;

    @OneToMany(mappedBy="doctor",cascade=CascadeType.ALL)
    private List<Patient> patients;

    @OneToMany(mappedBy="doctor",cascade=CascadeType.ALL)
    private List<DoctorNotification> doctorNotifications;

    @OneToMany(mappedBy = "doctor")
    private List<WellnessPlanAssign> wellnessPlanAssigns;

}