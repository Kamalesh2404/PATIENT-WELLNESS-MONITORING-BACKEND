package com.cts.pwms_Backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class PatientNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String description;
    private boolean isSeen;

    @ManyToOne
    @JoinColumn(name="patient_id", nullable=false)
    private Patient patient;

    private LocalDateTime timestamp;

    public void setIsSeen(boolean b) {
        isSeen = b;
    }
}
