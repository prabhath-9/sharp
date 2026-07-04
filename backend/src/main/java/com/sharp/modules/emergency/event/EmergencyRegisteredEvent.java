package com.sharp.modules.emergency.event;

import com.sharp.modules.emergency.Severity;

/** Published whenever a new emergency case is triaged and registered. */
public record EmergencyRegisteredEvent(
        Long emergencyCaseId,
        String patientName,
        Severity severity,
        String emergencyType
) {}
