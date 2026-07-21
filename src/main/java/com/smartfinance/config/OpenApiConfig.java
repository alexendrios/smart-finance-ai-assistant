package com.smartfinance.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

        private static final String SECURITY_SCHEME_NAME = "bearerAuth";

        @Bean
        public OpenAPI smartFinanceOpenApi() {

                return new OpenAPI()
                                .info(new Info()
                                                .title("Smart Finance AI Assistant API")
                                                .description("""
                                                                API do assistente financeiro inteligente.

                                                                Recursos:
                                                                - Autenticação JWT
                                                                - Gerenciamento financeiro
                                                                - Chat com IA usando Spring AI + Ollama
                                                                - Tool Calling para consultas financeiras
                                                                """)
                                                .version("0.1.0"))

                                .addSecurityItem(
                                                new SecurityRequirement()
                                                                .addList(SECURITY_SCHEME_NAME))

                                .components(
                                                new Components()
                                                                .addSecuritySchemes(
                                                                                SECURITY_SCHEME_NAME,
                                                                                new SecurityScheme()
                                                                                                .name(SECURITY_SCHEME_NAME)
                                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                                .scheme("bearer")
                                                                                                .bearerFormat("JWT")));
        }
}