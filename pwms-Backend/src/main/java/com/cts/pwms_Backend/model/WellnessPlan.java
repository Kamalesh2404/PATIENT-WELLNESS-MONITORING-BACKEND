package com.cts.pwms_Backend.model;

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
public class WellnessPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String planName;
    private int days;

    @OneToMany(mappedBy="wellnessPlan", cascade = CascadeType.ALL)
    private List<Patient> patient;


}
