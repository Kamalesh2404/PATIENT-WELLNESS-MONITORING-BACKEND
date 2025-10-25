package com.cts.pwms_Backend.controller;

import com.cts.pwms_Backend.Exception.PatientNotFoundException;
import com.cts.pwms_Backend.Exception.ResourceNotFoundException;
import com.cts.pwms_Backend.dto.ErrorResponse;

import com.cts.pwms_Backend.exception.AssignPlanNotFoundException;
import com.cts.pwms_Backend.exception.PatientNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(PatientNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(AssignPlanNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(AssignPlanNotFoundException ap) {
        ErrorResponse errorResponse=new ErrorResponse(
                ap.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }




    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex){
        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                LocalDateTime.now()

        );
        return new ResponseEntity<>(errorResponse,HttpStatus.NOT_FOUND);
    }

}
