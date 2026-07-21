package com.smartfinance.controller;

import com.smartfinance.dto.FinanceDtos.ChatRequest;
import com.smartfinance.dto.FinanceDtos.ChatResponse;
import com.smartfinance.dto.FinanceDtos.TextToSpeechRequest;
import com.smartfinance.service.ai.FinanceChatService;
import com.smartfinance.service.speech.SpeechToTextService;
import com.smartfinance.service.speech.TextToSpeechService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Tag(name = "Chat IA", description = "Endpoints de comandos em linguagem natural (texto e voz)")
public class ChatController {

    private final FinanceChatService financeChatService;
    private final SpeechToTextService speechToTextService;
    private final TextToSpeechService textToSpeechService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String reply = financeChatService.processMessage(request.message());
        return ResponseEntity.ok(new ChatResponse(reply));
    }

    /**
     * Recebe um áudio (webm, mp3, wav, m4a...), transcreve para texto via
     * Speech-to-Text e processa o comando normalmente pelo assistente de IA.
     * Requer OPENAI_API_KEY configurado no ambiente.
     */
    @PostMapping(value = "/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ChatResponse> chatByAudio(
            @Parameter(description = "Arquivo de áudio com o comando falado")
            @RequestPart("audio") MultipartFile audio) {

        String transcribedText = speechToTextService.transcribe(audio);
        String reply = financeChatService.processMessage(transcribedText);
        return ResponseEntity.ok(new ChatResponse(reply));
    }

    /**
     * Converte um texto (por exemplo, a resposta da IA) em áudio (MP3) via
     * Text-to-Speech. Requer OPENAI_API_KEY configurado no ambiente.
     */
    @PostMapping(value = "/speak", produces = "audio/mpeg")
    public ResponseEntity<byte[]> speak(@Valid @RequestBody TextToSpeechRequest request) {
        byte[] audio = textToSpeechService.synthesize(request.text());
        return ResponseEntity.ok()
                .header("Content-Type", "audio/mpeg")
                .body(audio);
    }
}
