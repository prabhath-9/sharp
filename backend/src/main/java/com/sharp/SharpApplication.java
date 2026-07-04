package com.sharp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * SHARP — Smart Hospital Resource & Patient Flow Intelligence Platform.
 *
 * <p>Async is enabled for non-blocking notification/audit dispatch and scheduling
 * for the emergency-priority recompute and low-stock scans introduced in later slices.
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class SharpApplication {

    public static void main(String[] args) {
        SpringApplication.run(SharpApplication.class, args);
    }
}
