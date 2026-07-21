package com.smartfinance.exception;

public class EmailAlreadyInUseException extends RuntimeException {
    public EmailAlreadyInUseException(String email) {
        super("O e-mail '%s' já está em uso".formatted(email));
    }
}
