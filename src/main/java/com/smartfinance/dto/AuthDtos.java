package com.smartfinance.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "O nome é obrigatório") String name,
            @NotBlank @Email(message = "E-mail inválido") String email,
            @NotBlank @Size(min = 8, message = "A senha deve ter ao menos 8 caracteres") String password
    ) {}

    public record LoginRequest(
            @NotBlank @Email(message = "E-mail inválido") String email,
            @NotBlank String password
    ) {}

    public record AuthResponse(
            String token,
            String tokenType,
            Long expiresInMs,
            Long userId,
            String name,
            String email
    ) {
        public static AuthResponse of(String token, long expiresInMs, Long userId, String name, String email) {
            return new AuthResponse(token, "Bearer", expiresInMs, userId, name, email);
        }
    }
}
