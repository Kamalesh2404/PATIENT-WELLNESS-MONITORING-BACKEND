package com.cts.pwms_Backend.dto;

import jakarta.validation.constraints.*; // Import all validation annotations

public record ChangePasswordRequestDto(

        @NotNull(message = "Mobile number cannot be null")
        @Min(value = 1000000000L, message = "Mobile number must be at least 10 digits")
        Long mobile,

        @NotNull(message = "User type (isDoctor) must be specified")
        Boolean isDoctor,

        @NotBlank(message = "New password cannot be empty")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@#$%&]).{6,}$",
                message = "Password must be at least 6 characters and include an uppercase letter, a lowercase letter, a number, and a special character (!@#$%&)"
        )
        String newPassword
) {
}