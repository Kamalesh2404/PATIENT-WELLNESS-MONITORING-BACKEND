package com.cts.pwms_Backend.model;

import com.cts.pwms_Backend.enums.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Request {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;

    private String patientId;
    private String requestDescription;
    private boolean isAccepted;

    @Enumerated(EnumType.STRING)
    private Category Category;

}
