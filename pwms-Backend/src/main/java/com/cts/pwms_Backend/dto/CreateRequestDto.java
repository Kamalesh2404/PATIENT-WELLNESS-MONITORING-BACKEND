package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.enums.Category;
import lombok.Data;


@Data
public class CreateRequestDto {
    private int patientId;
    private String requestDescription;
    private Category category;
}