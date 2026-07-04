package com.sharp.modules.bed;

import org.springframework.data.jpa.domain.Specification;

public final class BedSpecifications {

    private BedSpecifications() {}

    public static Specification<Bed> inDepartment(Long departmentId) {
        if (departmentId == null) return null;
        return (root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId);
    }

    public static Specification<Bed> hasType(BedType type) {
        if (type == null) return null;
        return (root, query, cb) -> cb.equal(root.get("bedType"), type);
    }

    public static Specification<Bed> hasStatus(BedStatus status) {
        if (status == null) return null;
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}
