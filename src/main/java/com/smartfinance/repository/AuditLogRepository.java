package com.smartfinance.repository;

import com.smartfinance.entity.AuditAction;
import com.smartfinance.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUserIdOrderByTimestampDesc(Long userId);

    List<AuditLog> findTop50ByOrderByTimestampDesc();

    // ---- Painel administrativo: auditoria de todos os usuários ----

    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

    Page<AuditLog> findByActionOrderByTimestampDesc(AuditAction action, Pageable pageable);

    Page<AuditLog> findByUserEmailContainingIgnoreCaseOrderByTimestampDesc(String userEmail, Pageable pageable);

    Page<AuditLog> findByActionAndUserEmailContainingIgnoreCaseOrderByTimestampDesc(
            AuditAction action, String userEmail, Pageable pageable);
}
