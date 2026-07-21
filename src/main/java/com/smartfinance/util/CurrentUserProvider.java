package com.smartfinance.util;

import com.smartfinance.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    /**
     * Retorna o usuário autenticado no contexto de segurança atual.
     * Deve ser usado dentro do escopo de uma requisição HTTP autenticada.
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new IllegalStateException("Nenhum usuário autenticado no contexto atual");
        }
        return user;
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
