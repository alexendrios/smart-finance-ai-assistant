package com.smartfinance.dto;

import com.smartfinance.entity.AuditAction;

import java.time.Instant;
import java.util.List;

public class AuditDtos {

    public record AuditLogResponse(
            Long id,
            AuditAction action,
            Long userId,
            String userEmail,
            String details,
            String ipAddress,
            Instant timestamp
    ) {}

    /**
     * Página de resultados retornada pelo painel administrativo de auditoria.
     */
    public record AuditLogPageResponse(
            List<AuditLogResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {}
}
