package com.sharp.modules.department;

import org.springframework.data.jpa.domain.Specification;

/** Reusable JPA Specifications for dynamic department queries. */
public final class DepartmentSpecifications {

    private DepartmentSpecifications() {}

    public static Specification<Department> search(String term) {
        if (term == null || term.isBlank()) {
            return null;
        }
        String like = "%" + term.toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), like),
                cb.like(cb.lower(root.get("code")), like),
                cb.like(cb.lower(root.get("description")), like));
    }
}
