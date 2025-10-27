package com.cts.pwms_Backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class ApiResponse<T> {
    private boolean status;
    private String message;
    private T data;
}
