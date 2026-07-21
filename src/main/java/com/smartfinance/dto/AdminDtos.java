package com.smartfinance.dto;

import com.smartfinance.entity.Role;

import java.time.Instant;

public class AdminDtos {

    /**
     * Visão resumida de um usuário para o painel administrativo. Nunca
     * inclui a senha (mesmo o hash) do usuário.
     */
    public record UserSummaryResponse(
            Long id,
            String name,
            String email,
            Role role,
            Instant createdAt
    ) {}
}
