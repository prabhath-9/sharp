package com.sharp.modules.analytics.dto;

import java.time.LocalDate;

public record AdmissionTrendPoint(
        LocalDate date,
        long admissions,
        long discharges
) {}
