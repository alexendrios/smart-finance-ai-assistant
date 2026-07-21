package com.smartfinance.config;

import com.smartfinance.tool.BalanceTool;
import com.smartfinance.tool.DashboardTool;
import com.smartfinance.tool.TransactionTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    private static final String SYSTEM_PROMPT = """
            Você é o Smart Finance AI Assistant, um assistente financeiro pessoal.

            Seu papel é interpretar comandos em linguagem natural (português do Brasil)
            sobre receitas, despesas, saldo e relatórios financeiros, e executar a ação
            correta usando as ferramentas (tools) disponíveis.

            Regras importantes:
            - Nunca invente valores ou dados financeiros: sempre utilize as ferramentas
              para consultar ou registrar informações reais do usuário.
            - Quando o usuário não informar a data de uma transação, assuma a data de hoje.
            - Ao cadastrar uma transação, escolha a categoria mais apropriada com base na
              descrição informada.
            - Responda sempre em português do Brasil, de forma objetiva, amigável e
              formatando valores monetários como R$ 0.000,00.
            - Se a solicitação não for relacionada a finanças pessoais, explique educadamente
              que você é especializado apenas em assuntos financeiros.
            """;

    @Bean
    public ChatClient chatClient(
            ChatModel chatModel,
            TransactionTool transactionTool,
            BalanceTool balanceTool,
            DashboardTool dashboardTool) {

        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .build();

        return ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(transactionTool, balanceTool, dashboardTool)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}