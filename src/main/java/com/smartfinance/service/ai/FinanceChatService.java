package com.smartfinance.service.ai;

import com.smartfinance.dto.FinanceDtos.ChatResponse;
import com.smartfinance.entity.AuditAction;
import com.smartfinance.entity.User;
import com.smartfinance.service.AuditService;
import com.smartfinance.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class FinanceChatService {

   private final ChatClient chatClient;
   private final CurrentUserProvider currentUserProvider;
   private final AuditService auditService;

   public ChatResponse processMessage(String message) {

      User user = currentUserProvider.getCurrentUser();

      String intent = detectIntent(message);

      String reply = chatClient
            .prompt()
            .user(message)
            .call()
            .content();

      auditService.record(
            AuditAction.CHAT_MESSAGE,
            user.getId(),
            user.getEmail(),
            "Mensagem: \"%s\"".formatted(truncate(message, 200)));

      return new ChatResponse(intent, reply);
   }

   /**
    * Detecta a intenção da mensagem do usuário.
    */
   private String detectIntent(String message) {

      if (message == null || message.isBlank()) {
         return "DESCONHECIDA";
      }

      String text = message.toLowerCase(Locale.ROOT);

      if (text.contains("saldo")
            || text.contains("quanto tenho")
            || text.contains("quanto possuo")
            || text.contains("meu saldo")) {
         return "CONSULTAR_SALDO";
      }

      if (text.contains("extrato")
            || text.contains("transações")
            || text.contains("transacoes")
            || text.contains("movimentações")
            || text.contains("movimentacoes")) {
         return "LISTAR_TRANSACOES";
      }

      if (text.contains("criar")
            || text.contains("adicionar")
            || text.contains("registrar")
            || text.contains("despesa")
            || text.contains("receita")) {
         return "CRIAR_TRANSACAO";
      }

      return "DESCONHECIDA";
   }

   private String truncate(String text, int maxLength) {
      if (text == null || text.length() <= maxLength) {
         return text;
      }
      return text.substring(0, maxLength) + "...";
   }
}