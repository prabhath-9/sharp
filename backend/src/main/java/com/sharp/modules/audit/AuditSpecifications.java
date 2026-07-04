package com.sharp.modules.audit;

import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class AuditSpecifications {

    private AuditSpecifications() {}

    public static Specification<AuditLog> forUser(Long userId) {
        if (userId == null) return null;
        return (root, query, cb) -> cb.equal(root.get("userId"), userId);
    }

    public static Specification<AuditLog> forEntityType(String entityType) {
        if (entityType == null || entityType.isBlank()) return null;
        return (root, query, cb) -> cb.equal(root.get("entityType"), entityType);
    }

    public static Specification<AuditLog> forAction(String action) {
        if (action == null || action.isBlank()) return null;
        return (root, query, cb) -> cb.equal(root.get("action"), action);
    }

    public static Specification<AuditLog> onDate(LocalDate date) {
        if (date == null) return null;
        return (root, query, cb) -> cb.between(
                root.get("timestamp"), date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }
}
