package com.smartfinance.service.ai;

import com.smartfinance.entity.AuditAction;
import com.smartfinance.entity.User;
import com.smartfinance.service.AuditService;
import com.smartfinance.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinanceChatService {

   private final ChatClient chatClient;
   private final CurrentUserProvider currentUserProvider;
   private final AuditService auditService;

   public String processMessage(String message) {

      User user = currentUserProvider.getCurrentUser();

      String reply = chatClient
            .prompt()
            .user(message)
            .call()
            .content();

      System.out.println(reply);

      

      auditService.record(
            AuditAction.CHAT_MESSAGE,
            user.getId(),
            user.getEmail(),
            "Mensagem: \"%s\"".formatted(truncate(message, 200)));

      return reply;
   }

   private String truncate(String text, int maxLength) {
      if (text == null || text.length() <= maxLength) {
         return text;
      }
      return text.substring(0, maxLength) + "...";
   }
}