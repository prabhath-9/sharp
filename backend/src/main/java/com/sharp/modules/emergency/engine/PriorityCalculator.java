package com.sharp.modules.emergency.engine;

import com.sharp.modules.emergency.Severity;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Computes an {@link com.sharp.modules.emergency.EmergencyCase}'s triage priority
 * score from four inputs: severity, age (children/elderly weighted up), emergency
 * type (via the pluggable {@link PriorityRule} strategy) and time already spent
 * waiting — so a lower-severity case that has waited long enough still surfaces.
 */
@Component
@RequiredArgsConstructor
public class PriorityCalculator {

    private static final Map<Severity, Integer> SEVERITY_WEIGHTS = Map.of(
            Severity.CRITICAL, 100,
            Severity.SEVERE, 70,
            Severity.MODERATE, 40,
            Severity.MINOR, 15);

    /** Points added per minute a WAITING case has not been seen (starvation guard). */
    private static final double WAITING_ESCALATION_PER_MINUTE = 0.5;

    private final PriorityRule priorityRule;

    public double calculate(Severity severity, Integer age, String emergencyType, long waitingMinutes) {
        double score = SEVERITY_WEIGHTS.getOrDefault(severity, 0);
        score += ageFactor(age);
        score += priorityRule.weight(emergencyType);
        score += waitingMinutes * WAITING_ESCALATION_PER_MINUTE;
        return score;
    }

    /** Children and the elderly are triaged more urgently at the same severity. */
    private double ageFactor(Integer age) {
        if (age == null) {
            return 0;
        }
        if (age <= 5 || age >= 65) {
            return 15;
        }
        if (age <= 12 || age >= 55) {
            return 8;
        }
        return 0;
    }
}
