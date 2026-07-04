package com.sharp.modules.emergency;

import com.sharp.modules.emergency.dto.EmergencyResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** Plain mapper (not MapStruct) since the response carries several derived/joined fields. */
@Component
public class EmergencyMapper {

    public EmergencyResponse toResponse(EmergencyCase c) {
        long waitingMinutes = Duration.between(
                c.getArrivalTime(),
                c.getResolvedAt() != null ? c.getResolvedAt() : LocalDateTime.now()
        ).toMinutes();

        return new EmergencyResponse(
                c.getId(),
                c.getPatient().getId(),
                c.getPatient().getFullName(),
                c.getPatient().getMrn(),
                c.getSeverity(),
                c.getEmergencyType(),
                c.getAgeSnapshot(),
                c.getPriorityScore(),
                c.getStatus(),
                c.getAssignedDoctor() != null ? c.getAssignedDoctor().getId() : null,
                c.getAssignedDoctor() != null ? c.getAssignedDoctor().getFullName() : null,
                c.getArrivalTime(),
                c.getResolvedAt(),
                Math.max(waitingMinutes, 0));
    }
}
