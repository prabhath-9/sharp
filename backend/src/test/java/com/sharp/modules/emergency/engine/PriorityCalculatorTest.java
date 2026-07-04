package com.sharp.modules.emergency.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.sharp.modules.emergency.Severity;
import org.junit.jupiter.api.Test;

/**
 * Verifies the exact triage scoring formula: severity weight + age factor +
 * emergency-type weight (via the pluggable {@link PriorityRule}) + waiting-time
 * escalation. Uses a fixed {@link PriorityRule} so the type contribution is known.
 */
class PriorityCalculatorTest {

    private final PriorityCalculator calculator = new PriorityCalculator(type -> 10.0);

    @Test
    void criticalElderlyLongWait_scoresHighest() {
        // 100 (CRITICAL) + 15 (age >= 65) + 10 (type) + 20*0.5 (waiting) = 135
        double score = calculator.calculate(Severity.CRITICAL, 77, "any", 20);
        assertThat(score).isCloseTo(135.0, within(0.001));
    }

    @Test
    void minorYoungAdultNoWait_scoresLowest() {
        // 15 (MINOR) + 0 (age 27, no bonus) + 10 (type) + 0 (no wait) = 25
        double score = calculator.calculate(Severity.MINOR, 27, "any", 0);
        assertThat(score).isCloseTo(25.0, within(0.001));
    }

    @Test
    void childUnderFive_getsFullAgeBonus() {
        double withChild = calculator.calculate(Severity.MODERATE, 4, "any", 0);
        double withAdult = calculator.calculate(Severity.MODERATE, 30, "any", 0);
        assertThat(withChild - withAdult).isCloseTo(15.0, within(0.001));
    }

    @Test
    void middleAged_getsPartialAgeBonus() {
        // ages 55-64 (and 13-54 excluded from bonus) get the smaller +8 bump
        double middleAged = calculator.calculate(Severity.MODERATE, 60, "any", 0);
        double primeAdult = calculator.calculate(Severity.MODERATE, 30, "any", 0);
        assertThat(middleAged - primeAdult).isCloseTo(8.0, within(0.001));
    }

    @Test
    void nullAge_contributesNoBonus() {
        double withNullAge = calculator.calculate(Severity.MODERATE, null, "any", 0);
        double withPrimeAdult = calculator.calculate(Severity.MODERATE, 30, "any", 0);
        assertThat(withNullAge).isCloseTo(withPrimeAdult, within(0.001));
    }

    @Test
    void waitingTime_escalatesLinearly() {
        double at10Min = calculator.calculate(Severity.MINOR, 30, "any", 10);
        double at30Min = calculator.calculate(Severity.MINOR, 30, "any", 30);
        // 20 extra minutes * 0.5 points/minute = 10 point increase
        assertThat(at30Min - at10Min).isCloseTo(10.0, within(0.001));
    }

    @Test
    void higherSeverity_alwaysOutranksLowerSeverity_evenWithNoWait() {
        double criticalNoWait = calculator.calculate(Severity.CRITICAL, 30, "any", 0);
        double minorLongWait = calculator.calculate(Severity.MINOR, 30, "any", 60); // +30 from waiting
        assertThat(criticalNoWait).isGreaterThan(minorLongWait);
    }
}
