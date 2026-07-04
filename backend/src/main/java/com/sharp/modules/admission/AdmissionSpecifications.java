package com.sharp.modules.admission;

import org.springframework.data.jpa.domain.Specification;

public final class AdmissionSpecifications {

    private AdmissionSpecifications() {}

    public static Specification<Admission> hasStatus(AdmissionStatus status) {
        if (status == null) return null;
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Admission> forPatient(Long patientId) {
        if (patientId == null) return null;
        return (root, query, cb) -> cb.equal(root.get("patient").get("id"), patientId);
    }
}
