package com.sharp.modules.emergency.engine;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Default {@link PriorityRule}: a lookup table of known emergency types, matched
 * case-insensitively on a contained keyword, falling back to a baseline weight for
 * anything unrecognized. Swappable for a different clinical protocol without
 * touching {@link com.sharp.modules.emergency.engine.PriorityCalculator}.
 */
@Component
public class DefaultPriorityRule implements PriorityRule {

    private static final double DEFAULT_WEIGHT = 5.0;

    private final Map<String, Double> weights = new HashMap<>();

    public DefaultPriorityRule() {
        weights.put("cardiac arrest", 25.0);
        weights.put("stroke", 22.0);
        weights.put("seizure", 18.0);
        weights.put("trauma", 16.0);
        weights.put("gunshot", 25.0);
        weights.put("breathing", 20.0);
        weights.put("fracture", 8.0);
        weights.put("fever", 5.0);
        weights.put("sprain", 3.0);
    }

    @Override
    public double weight(String emergencyType) {
        if (emergencyType == null) {
            return DEFAULT_WEIGHT;
        }
        String lower = emergencyType.toLowerCase();
        return weights.entrySet().stream()
                .filter(e -> lower.contains(e.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(DEFAULT_WEIGHT);
    }
}
