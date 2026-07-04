package com.sharp.modules.audit;

import com.sharp.common.security.CurrentUser;
import java.lang.reflect.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Cross-cutting audit trail: any {@code @Audited} service method is recorded
 * here after it completes successfully, decoupled from the method's own logic.
 * A method that throws is never audited (nothing actually happened).
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    @AfterReturning(pointcut = "@annotation(audited)", returning = "result")
    public void audit(JoinPoint joinPoint, Audited audited, Object result) {
        try {
            Long entityId = extractEntityId(joinPoint.getArgs(), result);
            String methodName = ((MethodSignature) joinPoint.getSignature()).getMethod().getName();

            auditLogRepository.save(AuditLog.builder()
                    .userId(CurrentUser.id())
                    .action(audited.action())
                    .entityType(audited.entityType())
                    .entityId(entityId)
                    .details("via " + methodName + "()")
                    .ipAddress(currentClientIp())
                    .build());
        } catch (Exception e) {
            // Auditing must never break the actual business operation it observes.
            log.warn("Failed to write audit log for {}", audited.action(), e);
        }
    }

    private Long extractEntityId(Object[] args, Object result) {
        for (Object arg : args) {
            if (arg instanceof Long id) {
                return id;
            }
        }
        return extractIdFromResult(result);
    }

    private Long extractIdFromResult(Object result) {
        if (result == null) {
            return null;
        }
        try {
            Method idAccessor = result.getClass().getMethod("id"); // record-style accessor
            Object value = idAccessor.invoke(result);
            return value instanceof Long id ? id : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private String currentClientIp() {
        try {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attrs != null ? attrs.getRequest().getRemoteAddr() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
