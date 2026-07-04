package com.sharp.modules.patient;

import org.springframework.data.jpa.domain.Specification;

public final class PatientSpecifications {

    private PatientSpecifications() {}

    public static Specification<Patient> search(String term) {
        if (term == null || term.isBlank()) return null;
        String like = "%" + term.toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("fullName")), like),
                cb.like(cb.lower(root.get("mrn")), like),
                cb.like(cb.lower(root.get("phone")), like),
                cb.like(cb.lower(root.get("email")), like));
    }

    public static Specification<Patient> hasGender(Gender gender) {
        if (gender == null) return null;
        return (root, query, cb) -> cb.equal(root.get("gender"), gender);
    }

    public static Specification<Patient> isActive(Boolean active) {
        if (active == null) return null;
        return (root, query, cb) -> cb.equal(root.get("active"), active);
    }
}
