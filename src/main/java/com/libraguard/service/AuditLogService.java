package com.libraguard.service;

import com.libraguard.model.AuditLog;
import com.libraguard.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public AuditLog record(String actor, String action, String target, String details) {
        String safeActor = (actor == null || actor.isBlank()) ? "system" : actor.trim();
        String safeAction = (action == null || action.isBlank()) ? "ISLEM" : action.trim();
        String safeTarget = (target == null || target.isBlank()) ? "-" : target.trim();
        String safeDetails = details == null ? "" : details.trim();
        return auditLogRepository.save(new AuditLog(safeActor, safeAction, safeTarget, safeDetails));
    }

    @Transactional(readOnly = true)
    public List<AuditLog> listRecent(String actionFilter) {
        if (actionFilter != null && !actionFilter.isBlank()) {
            return auditLogRepository.findByActionIgnoreCaseOrderByCreatedAtDesc(actionFilter.trim());
        }
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc();
    }
}
