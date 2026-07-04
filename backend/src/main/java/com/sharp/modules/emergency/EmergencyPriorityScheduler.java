package com.sharp.modules.emergency;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically escalates WAITING cases' priority as their wait time grows, so a
 * lower-severity patient is never left behind indefinitely by a stream of
 * higher-severity arrivals.
 */
@Component
@RequiredArgsConstructor
public class EmergencyPriorityScheduler {

    private final EmergencyService emergencyService;

    @Scheduled(fixedRate = 60_000)
    public void recomputeWaitingPriorities() {
        emergencyService.recomputeWaiting();
    }
}
