package com.smartfinance.controller;

import com.smartfinance.dto.AdminDtos.UserSummaryResponse;
import com.smartfinance.dto.AuditDtos.AuditLogPageResponse;
import com.smartfinance.dto.AuditDtos.AuditLogResponse;
import com.smartfinance.entity.AuditAction;
import com.smartfinance.entity.AuditLog;
import com.smartfinance.entity.User;
import com.smartfinance.repository.UserRepository;
import com.smartfinance.service.AuditService;
import com.smartfinance.util.CurrentUserProvider;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
@Tag(name = "Auditoria", description = "Histórico de ações sensíveis (login, transações, chat)")
public class AuditController {

    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;
    private final UserRepository userRepository;

    /**
     * Retorna o histórico de auditoria do usuário autenticado.
     */
    @GetMapping("/me")
    public ResponseEntity<List<AuditLogResponse>> myAuditTrail() {
        Long userId = currentUserProvider.getCurrentUserId();
        return ResponseEntity.ok(auditService.findRecentForUser(userId).stream()
                .map(this::toResponse)
                .toList());
    }

    /**
     * Painel administrativo: histórico de auditoria de todos os usuários,
     * paginado e com filtros opcionais por tipo de ação e e-mail. Acesso
     * restrito a usuários com papel ADMIN.
     */
    @GetMapping("/admin/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuditLogPageResponse> allAuditTrails(
            @Parameter(description = "Filtra por tipo de ação (ex.: LOGIN, TRANSACTION_CREATED)")
            @RequestParam(required = false) AuditAction action,
            @Parameter(description = "Filtra por e-mail do usuário (busca parcial)")
            @RequestParam(required = false) String userEmail,
            @Parameter(description = "Número da página, começando em 0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de itens por página")
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        Page<AuditLog> result = auditService.findAllForAdmin(action, userEmail, pageable);

        return ResponseEntity.ok(new AuditLogPageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()));
    }

    /**
     * Painel administrativo: visão geral de todos os usuários cadastrados
     * (sem dados sensíveis como senha). Acesso restrito a usuários com
     * papel ADMIN.
     */
    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserSummaryResponse>> allUsers() {
        List<UserSummaryResponse> users = userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(users);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getAction(),
                log.getUserId(),
                log.getUserEmail(),
                log.getDetails(),
                log.getIpAddress(),
                log.getTimestamp());
    }

    private UserSummaryResponse toResponse(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
    }
}
