package com.sharp.modules.audit;

import com.sharp.modules.audit.dto.AuditLogResponse;
import com.sharp.modules.user.UserRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Override
    public Page<AuditLogResponse> list(Long userId, String entityType, String action, LocalDate date, Pageable pageable) {
        Specification<AuditLog> spec = Specification.allOf(
                AuditSpecifications.forUser(userId),
                AuditSpecifications.forEntityType(entityType),
                AuditSpecifications.forAction(action),
                AuditSpecifications.onDate(date));
        return auditLogRepository.findAll(spec, pageable).map(this::toResponse);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        String username = log.getUserId() != null
                ? userRepository.findById(log.getUserId()).map(u -> u.getUsername()).orElse("unknown")
                : "system";
        return new AuditLogResponse(log.getId(), log.getUserId(), username, log.getAction(),
                log.getEntityType(), log.getEntityId(), log.getDetails(), log.getIpAddress(), log.getTimestamp());
    }
}
