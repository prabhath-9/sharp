package com.sharp.modules.analytics.dto;

import com.sharp.modules.emergency.Severity;

public record SeverityWaitingTime(
        Severity severity,
        double averageMinutes,
        long sampleCount
) {}
