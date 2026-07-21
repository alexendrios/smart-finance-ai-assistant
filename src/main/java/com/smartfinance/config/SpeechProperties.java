package com.smartfinance.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "openai")
public record SpeechProperties(
        String apiKey,
        Stt stt,
        Tts tts) {

    public record Stt(String model) {
        public Stt {
            if (model == null || model.isBlank()) {
                model = "whisper-1";
            }
        }
    }

    public record Tts(String model, String voice) {
        public Tts {
            if (model == null || model.isBlank()) {
                model = "tts-1";
            }
            if (voice == null || voice.isBlank()) {
                voice = "alloy";
            }
        }
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
