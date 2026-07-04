package com.sharp.modules.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a service method whose successful completion should be recorded in the
 * audit trail. Picked up by {@link AuditAspect}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Audited {

    /** Short verb describing what happened, e.g. "CREATE", "DELETE", "ALLOCATE". */
    String action();

    /** The domain entity affected, e.g. "PATIENT", "BED", "EMERGENCY_CASE". */
    String entityType();
}
