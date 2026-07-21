package com.smartfinance.service;

import com.smartfinance.entity.AuditAction;
import com.smartfinance.entity.AuditLog;
import com.smartfinance.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * Serviço central de auditoria. Grava um log para cada ação sensível
 * (autenticação, criação/alteração/remoção de transações, uso do chat).
 *
 * O registro roda em uma transação própria (REQUIRES_NEW) para que uma
 * falha ao gravar auditoria nunca reverta a operação de negócio original,
 * e para que a auditoria de uma operação que falhou ainda seja persistida.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditAction action, Long userId, String userEmail, String details) {
        try {
            AuditLog log = AuditLog.builder()
                    .action(action)
                    .userId(userId)
                    .userEmail(userEmail)
                    .details(details)
                    .ipAddress(currentClientIp())
                    .build();

            auditLogRepository.save(log);
        } catch (Exception ex) {
            // Auditoria nunca deve quebrar o fluxo principal da aplicação.
            log.warn("Falha ao registrar log de auditoria [{}]: {}", action, ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<AuditLog> findRecentForUser(Long userId) {
        return auditLogRepository.findByUserIdOrderByTimestampDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> findRecentGlobal() {
        return auditLogRepository.findTop50ByOrderByTimestampDesc();
    }

    /**
     * Consulta paginada usada pelo painel administrativo de auditoria,
     * permitindo visualizar e filtrar as ações de todos os usuários por
     * tipo de ação e/ou e-mail (busca parcial, case-insensitive).
     */
    @Transactional(readOnly = true)
    public Page<AuditLog> findAllForAdmin(AuditAction action, String userEmail, Pageable pageable) {
        boolean hasAction = action != null;
        boolean hasEmail = userEmail != null && !userEmail.isBlank();

        if (hasAction && hasEmail) {
            return auditLogRepository.findByActionAndUserEmailContainingIgnoreCaseOrderByTimestampDesc(
                    action, userEmail, pageable);
        }
        if (hasAction) {
            return auditLogRepository.findByActionOrderByTimestampDesc(action, pageable);
        }
        if (hasEmail) {
            return auditLogRepository.findByUserEmailContainingIgnoreCaseOrderByTimestampDesc(userEmail, pageable);
        }
        return auditLogRepository.findAllByOrderByTimestampDesc(pageable);
    }

    private String currentClientIp() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attrs == null) {
            return null;
        }

        HttpServletRequest request = attrs.getRequest();
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
