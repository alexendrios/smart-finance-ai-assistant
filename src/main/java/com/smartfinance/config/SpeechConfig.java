package com.smartfinance.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(SpeechProperties.class)
public class SpeechConfig {

    /**
     * Cliente HTTP para os endpoints de áudio da OpenAI (transcrição e
     * síntese de voz). Usado apenas se `openai.api-key` estiver definido.
     */
    @Bean
    public RestClient openAiRestClient(SpeechProperties speechProperties) {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.openai.com/v1");

        if (speechProperties.isConfigured()) {
            builder.defaultHeader("Authorization", "Bearer " + speechProperties.apiKey());
        }

        return builder.build();
    }
}
