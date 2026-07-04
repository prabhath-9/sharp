package com.sharp.modules.patient.dto;

import com.sharp.modules.patient.Gender;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PatientResponse(
        Long id,
        String mrn,
        String fullName,
        LocalDate dateOfBirth,
        int age,
        Gender gender,
        String bloodGroup,
        String phone,
        String email,
        String address,
        String emergencyContact,
        boolean active,
        LocalDateTime createdAt
) {}
