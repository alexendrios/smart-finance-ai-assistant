package com.smartfinance.service.speech;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartfinance.config.SpeechProperties;
import com.smartfinance.exception.SpeechProviderNotConfiguredException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Implementação de Speech-to-Text usando a API de transcrição (Whisper) da
 * OpenAI. Requer a variável de ambiente OPENAI_API_KEY.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OpenAiSpeechToTextService implements SpeechToTextService {

    private final RestClient openAiRestClient;
    private final SpeechProperties speechProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String transcribe(MultipartFile audio) {
        if (!speechProperties.isConfigured()) {
            throw new SpeechProviderNotConfiguredException(
                    "Reconhecimento de voz indisponível: defina a variável de ambiente OPENAI_API_KEY.");
        }

        try {
            ByteArrayResource fileResource = new ByteArrayResource(audio.getBytes()) {
                @Override
                public String getFilename() {
                    return audio.getOriginalFilename() != null ? audio.getOriginalFilename() : "audio.webm";
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileResource);
            body.add("model", speechProperties.stt().model());

            String responseBody = openAiRestClient.post()
                    .uri("/audio/transcriptions")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(responseBody);
            return json.path("text").asText("");

        } catch (IOException e) {
            throw new IllegalStateException("Falha ao ler o arquivo de áudio enviado", e);
        }
    }
}
