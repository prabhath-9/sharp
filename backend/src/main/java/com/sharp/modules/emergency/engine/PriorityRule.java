package com.sharp.modules.emergency.engine;

/** Strategy for scoring an emergency type's contribution to triage priority. */
@FunctionalInterface
public interface PriorityRule {

    double weight(String emergencyType);
}
