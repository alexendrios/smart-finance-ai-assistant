package com.smartfinance.service.speech;

import com.smartfinance.config.SpeechProperties;
import com.smartfinance.exception.SpeechProviderNotConfiguredException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitários dos serviços de voz (Speech-to-Text e Text-to-Speech)
 * focados no contrato mais importante para quem consome os endpoints de
 * voz: quando o provedor (OpenAI) não está configurado, o serviço deve
 * falhar de forma rápida e explícita, sem tentar chamar a API externa.
 */
class SpeechServicesUnitTest {

    private final RestClient unusedRestClient = Mockito.mock(RestClient.class);

    @Test
    void speechToText_lancaExcecaoQuandoApiKeyNaoConfigurada() {
        SpeechProperties propertiesSemApiKey =
                new SpeechProperties(null, new SpeechProperties.Stt(null), new SpeechProperties.Tts(null, null));

        OpenAiSpeechToTextService service = new OpenAiSpeechToTextService(unusedRestClient, propertiesSemApiKey);

        MockMultipartFile audio = new MockMultipartFile("audio", "comando.webm", "audio/webm", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> service.transcribe(audio))
                .isInstanceOf(SpeechProviderNotConfiguredException.class)
                .hasMessageContaining("OPENAI_API_KEY");

        Mockito.verifyNoInteractions(unusedRestClient);
    }

    @Test
    void speechToText_lancaExcecaoQuandoApiKeyEmBranco() {
        SpeechProperties propertiesApiKeyEmBranco =
                new SpeechProperties("   ", new SpeechProperties.Stt(null), new SpeechProperties.Tts(null, null));

        OpenAiSpeechToTextService service = new OpenAiSpeechToTextService(unusedRestClient, propertiesApiKeyEmBranco);

        MockMultipartFile audio = new MockMultipartFile("audio", "comando.webm", "audio/webm", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> service.transcribe(audio))
                .isInstanceOf(SpeechProviderNotConfiguredException.class);
    }

    @Test
    void textToSpeech_lancaExcecaoQuandoApiKeyNaoConfigurada() {
        SpeechProperties propertiesSemApiKey =
                new SpeechProperties(null, new SpeechProperties.Stt(null), new SpeechProperties.Tts(null, null));

        OpenAiTextToSpeechService service = new OpenAiTextToSpeechService(unusedRestClient, propertiesSemApiKey);

        assertThatThrownBy(() -> service.synthesize("Olá, este é um teste"))
                .isInstanceOf(SpeechProviderNotConfiguredException.class)
                .hasMessageContaining("OPENAI_API_KEY");

        Mockito.verifyNoInteractions(unusedRestClient);
    }

    @Test
    void speechProperties_aplicaValoresPadraoQuandoModeloOuVozNaoInformados() {
        SpeechProperties properties = new SpeechProperties(
                "sk-fake-key", new SpeechProperties.Stt(null), new SpeechProperties.Tts(null, null));

        org.assertj.core.api.Assertions.assertThat(properties.isConfigured()).isTrue();
        org.assertj.core.api.Assertions.assertThat(properties.stt().model()).isEqualTo("whisper-1");
        org.assertj.core.api.Assertions.assertThat(properties.tts().model()).isEqualTo("tts-1");
        org.assertj.core.api.Assertions.assertThat(properties.tts().voice()).isEqualTo("alloy");
    }
}
