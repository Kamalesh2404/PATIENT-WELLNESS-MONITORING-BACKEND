package com.cts.pwms_Backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class PatientNotification extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String description;
    private boolean isSeen;

    @ManyToOne
    @JoinColumn(name="patient_id", nullable=false)
    @JsonIgnore
    private Patient patient;

    private LocalDateTime timestamp;

}
