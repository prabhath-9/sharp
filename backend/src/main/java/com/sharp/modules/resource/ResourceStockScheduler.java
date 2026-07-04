package com.sharp.modules.resource;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Periodic safety net: catches any stock-status drift and re-notifies real transitions. */
@Component
@RequiredArgsConstructor
public class ResourceStockScheduler {

    private final ResourceService resourceService;

    @Scheduled(fixedRate = 5 * 60_000)
    public void scanLowStock() {
        resourceService.recomputeAllStatuses();
    }
}
