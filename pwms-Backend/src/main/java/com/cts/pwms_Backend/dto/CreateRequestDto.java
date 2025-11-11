package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.enums.Category;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class CreateRequestDto {

    @NotNull(message = "Patient ID cannot be null")
    @Min(value = 1, message = "Patient ID must be a positive number")
    private Integer patientId;

    @NotBlank(message = "Request description cannot be empty")
    @Size(max = 500, message = "Description must be between 10 and 500 characters")
    private String requestDescription;

    @NotNull(message = "Category cannot be null")
    private Category category;
}