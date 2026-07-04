package com.sharp.modules.analytics.dto;

import java.time.LocalDate;

public record PatientTrendPoint(
        LocalDate date,
        long newPatients
) {}
