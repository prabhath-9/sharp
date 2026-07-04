package com.sharp.modules.audit;

import com.sharp.modules.audit.dto.AuditLogResponse;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {

    Page<AuditLogResponse> list(Long userId, String entityType, String action, LocalDate date, Pageable pageable);
}
