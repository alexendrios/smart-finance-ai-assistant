package com.smartfinance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartfinance.dto.FinanceDtos.ChatResponse;
import com.smartfinance.dto.FinanceDtos.TextToSpeechRequest;
import com.smartfinance.exception.SpeechProviderNotConfiguredException;
import com.smartfinance.security.JwtAuthenticationFilter;
import com.smartfinance.service.ai.FinanceChatService;
import com.smartfinance.service.speech.SpeechToTextService;
import com.smartfinance.service.speech.TextToSpeechService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes dos endpoints de voz (/chat/audio e /chat/speak).
 */
@WebMvcTest(controllers = ChatController.class)
@AutoConfigureMockMvc(addFilters = false)
class ChatControllerVoiceTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockBean
        private FinanceChatService financeChatService;

        @MockBean
        private SpeechToTextService speechToTextService;

        @MockBean
        private TextToSpeechService textToSpeechService;

        @MockBean
        private JwtAuthenticationFilter jwtAuthenticationFilter;

        @Test
        void chatByAudio_transcreveEProcessaComandoComSucesso() throws Exception {

                MockMultipartFile audioFile = new MockMultipartFile(
                                "audio",
                                "comando.webm",
                                "audio/webm",
                                "conteudo-fake-de-audio".getBytes());

                when(speechToTextService.transcribe(any()))
                                .thenReturn("Gastei 50 reais no mercado");

                when(financeChatService.processMessage("Gastei 50 reais no mercado"))
                                .thenReturn(new ChatResponse(
                                                "CRIAR_TRANSACAO",
                                                "Despesa de R$ 50,00 registrada em Alimentação."));

                mockMvc.perform(multipart("/chat/audio").file(audioFile))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.intent").value("CRIAR_TRANSACAO"))
                                .andExpect(jsonPath("$.reply")
                                                .value("Despesa de R$ 50,00 registrada em Alimentação."));

                verify(speechToTextService).transcribe(any());
                verify(financeChatService).processMessage("Gastei 50 reais no mercado");
        }

        @Test
        void chatByAudio_retorna503QuandoProvedorDeVozNaoConfigurado() throws Exception {

                MockMultipartFile audioFile = new MockMultipartFile(
                                "audio",
                                "comando.webm",
                                "audio/webm",
                                "conteudo-fake-de-audio".getBytes());

                when(speechToTextService.transcribe(any()))
                                .thenThrow(new SpeechProviderNotConfiguredException(
                                                "Reconhecimento de voz indisponível: defina a variável de ambiente OPENAI_API_KEY."));

                mockMvc.perform(multipart("/chat/audio").file(audioFile))
                                .andExpect(status().isServiceUnavailable())
                                .andExpect(jsonPath("$.error")
                                                .value("Reconhecimento de voz indisponível: defina a variável de ambiente OPENAI_API_KEY."));
        }

        @Test
        void chatByAudio_retorna400QuandoArquivoDeAudioNaoEnviado() throws Exception {

                mockMvc.perform(multipart("/chat/audio"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void speak_retornaAudioMp3ComSucesso() throws Exception {

                byte[] fakeMp3Bytes = "conteudo-fake-mp3".getBytes();

                when(textToSpeechService.synthesize(anyString()))
                                .thenReturn(fakeMp3Bytes);

                TextToSpeechRequest request = new TextToSpeechRequest("Seu saldo atual é de R$ 500,00.");

                mockMvc.perform(post("/chat/speak")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsBytes(request)))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType("audio/mpeg"))
                                .andExpect(content().bytes(fakeMp3Bytes));

                verify(textToSpeechService)
                                .synthesize("Seu saldo atual é de R$ 500,00.");
        }

        @Test
        void speak_retorna503QuandoProvedorDeVozNaoConfigurado() throws Exception {

                when(textToSpeechService.synthesize(anyString()))
                                .thenThrow(new SpeechProviderNotConfiguredException(
                                                "Síntese de voz indisponível: defina a variável de ambiente OPENAI_API_KEY."));

                TextToSpeechRequest request = new TextToSpeechRequest("Texto qualquer");

                mockMvc.perform(post("/chat/speak")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsBytes(request)))
                                .andExpect(status().isServiceUnavailable())
                                .andExpect(jsonPath("$.error")
                                                .value("Síntese de voz indisponível: defina a variável de ambiente OPENAI_API_KEY."));
        }

        @Test
        void speak_retorna400QuandoTextoEmBranco() throws Exception {

                TextToSpeechRequest request = new TextToSpeechRequest("   ");

                mockMvc.perform(post("/chat/speak")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsBytes(request)))
                                .andExpect(status().isBadRequest());
        }
}