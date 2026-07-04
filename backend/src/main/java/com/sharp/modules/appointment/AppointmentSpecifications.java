package com.sharp.modules.appointment;

import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class AppointmentSpecifications {

    private AppointmentSpecifications() {}

    public static Specification<Appointment> forDoctor(Long doctorId) {
        if (doctorId == null) return null;
        return (root, query, cb) -> cb.equal(root.get("doctor").get("id"), doctorId);
    }

    public static Specification<Appointment> forPatient(Long patientId) {
        if (patientId == null) return null;
        return (root, query, cb) -> cb.equal(root.get("patient").get("id"), patientId);
    }

    public static Specification<Appointment> hasStatus(AppointmentStatus status) {
        if (status == null) return null;
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Appointment> onDate(LocalDate date) {
        if (date == null) return null;
        return (root, query, cb) -> cb.between(
                root.get("scheduledAt"), date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }
}
