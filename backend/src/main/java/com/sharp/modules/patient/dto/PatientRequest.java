package com.sharp.modules.patient.dto;

import com.sharp.modules.patient.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PatientRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotNull Gender gender,
        @Size(max = 5) String bloodGroup,
        @Size(max = 20) String phone,
        @Email @Size(max = 120) String email,
        @Size(max = 255) String address,
        @Size(max = 120) String emergencyContact
) {}
