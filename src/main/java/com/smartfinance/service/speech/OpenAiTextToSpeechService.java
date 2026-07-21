package com.smartfinance.service.speech;

import com.smartfinance.config.SpeechProperties;
import com.smartfinance.exception.SpeechProviderNotConfiguredException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Implementação de Text-to-Speech usando a API de áudio da OpenAI. Requer a
 * variável de ambiente OPENAI_API_KEY.
 */
@Service
@RequiredArgsConstructor
public class OpenAiTextToSpeechService implements TextToSpeechService {

    private final RestClient openAiRestClient;
    private final SpeechProperties speechProperties;

    @Override
    public byte[] synthesize(String text) {
        if (!speechProperties.isConfigured()) {
            throw new SpeechProviderNotConfiguredException(
                    "Síntese de voz indisponível: defina a variável de ambiente OPENAI_API_KEY.");
        }

        Map<String, Object> requestBody = Map.of(
                "model", speechProperties.tts().model(),
                "voice", speechProperties.tts().voice(),
                "input", text);

        return openAiRestClient.post()
                .uri("/audio/speech")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(byte[].class);
    }
}
