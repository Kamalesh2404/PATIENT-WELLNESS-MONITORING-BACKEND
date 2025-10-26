package com.cts.pwms_Backend.projection;

import com.cts.pwms_Backend.enums.Category;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public interface DoctorSummary {
    int getId();

    String getFname();
    String getLname();
    int getTotalExperience();
    Long getMobile();
    Category getDepartment();
}
