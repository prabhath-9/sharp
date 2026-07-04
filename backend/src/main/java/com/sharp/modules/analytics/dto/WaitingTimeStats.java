package com.sharp.modules.analytics.dto;

import java.util.List;

public record WaitingTimeStats(
        double currentQueueAverageMinutes,
        long currentQueueSize,
        List<SeverityWaitingTime> resolvedBySeverity
) {}
