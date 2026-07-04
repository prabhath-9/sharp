package com.sharp.modules.doctor;

import org.springframework.data.jpa.domain.Specification;

public final class DoctorSpecifications {

    private DoctorSpecifications() {}

    public static Specification<Doctor> search(String term) {
        if (term == null || term.isBlank()) return null;
        String like = "%" + term.toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("fullName")), like),
                cb.like(cb.lower(root.get("email")), like),
                cb.like(cb.lower(root.get("specialization")), like),
                cb.like(cb.lower(root.get("licenseNo")), like));
    }

    public static Specification<Doctor> inDepartment(Long departmentId) {
        if (departmentId == null) return null;
        return (root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId);
    }

    public static Specification<Doctor> hasAvailability(DoctorAvailability availability) {
        if (availability == null) return null;
        return (root, query, cb) -> cb.equal(root.get("availability"), availability);
    }
}
