package com.smartfinance.exception;

/**
 * Lançada quando um endpoint de voz é chamado mas nenhuma chave de API de
 * provedor de fala (ex.: OPENAI_API_KEY) foi configurada.
 */
public class SpeechProviderNotConfiguredException extends RuntimeException {

    public SpeechProviderNotConfiguredException(String message) {
        super(message);
    }
}
