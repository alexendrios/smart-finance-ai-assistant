package com.smartfinance.service.speech;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstração de reconhecimento de voz (Speech-to-Text). Permite trocar o
 * provedor (OpenAI Whisper, Azure, Google, um modelo local, etc.) sem
 * alterar o restante da aplicação.
 */
public interface SpeechToTextService {

    /**
     * Transcreve um arquivo de áudio (ex.: webm, mp3, wav, m4a) para texto.
     */
    String transcribe(MultipartFile audio);
}
