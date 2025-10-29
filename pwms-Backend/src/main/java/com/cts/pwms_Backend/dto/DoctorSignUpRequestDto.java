package com.cts.pwms_Backend.dto;

import com.cts.pwms_Backend.enums.Category;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record DoctorSignUpRequestDto(

        @NotBlank(message = "first name is required")
        String fname,

//        @NotBlank(message = "last name is required")
        String lname,

        @NotNull(message = "Experience is required")
        int totalExperience,

        @NotNull(message = "Mobile Number is required")
        @Digits(integer = 10, fraction = 0, message = "Contact number must be 10 digits")
        Long mobile,

        @NotBlank(message = "Password is required")
        @Size(min = 6,message = "Password must be at least 6 characters")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,}$",
                message = "Password must contain at least one uppercase letter, one number, and one special character"
        )
        String password,

        @NotNull(message = "Department is required")
        Category department


) {
}
