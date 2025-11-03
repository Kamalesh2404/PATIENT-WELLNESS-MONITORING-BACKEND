package com.cts.pwms_Backend.dto;

import java.time.LocalDate;
import java.util.Date;

public record PatientDocDto(
        PatientDto patient,
        LocalDate assignDate
) {
}
