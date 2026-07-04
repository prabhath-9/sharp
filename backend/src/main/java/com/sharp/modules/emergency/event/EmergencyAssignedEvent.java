package com.sharp.modules.emergency.event;

/** Published when a doctor is assigned to an emergency case. */
public record EmergencyAssignedEvent(
        Long emergencyCaseId,
        String patientName,
        Long doctorId,
        Long doctorUserId
) {}
