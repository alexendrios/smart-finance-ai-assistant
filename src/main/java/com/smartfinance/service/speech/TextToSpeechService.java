package com.smartfinance.service.speech;

/**
 * Abstração de síntese de voz (Text-to-Speech). Permite trocar o provedor
 * sem alterar o restante da aplicação.
 */
public interface TextToSpeechService {

    /**
     * Converte um texto em áudio (formato MP3) e retorna os bytes gerados.
     */
    byte[] synthesize(String text);
}
