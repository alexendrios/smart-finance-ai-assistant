package com.smartfinance;

import com.smartfinance.dto.AuditDtos.AuditLogResponse;
import com.smartfinance.dto.AuthDtos.AuthResponse;
import com.smartfinance.dto.AuthDtos.LoginRequest;
import com.smartfinance.dto.AuthDtos.RegisterRequest;
import com.smartfinance.dto.FinanceDtos.DashboardResponse;
import com.smartfinance.dto.TransactionDtos.TransactionRequest;
import com.smartfinance.dto.TransactionDtos.TransactionResponse;
import com.smartfinance.entity.AuditAction;
import com.smartfinance.entity.TransactionType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de integração ponta a ponta usando um Postgres real via
 * Testcontainers: cadastra um usuário, autentica, registra uma transação,
 * confere o dashboard consolidado e valida que as ações ficaram registradas
 * na trilha de auditoria.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class TransactionFlowIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("smartfinance_test")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    private static String jwtToken;
    private static Long userId;

    @BeforeAll
    static void ensureContainerStarted() {
        assertThat(postgres.isRunning()).isTrue();
    }

    @Test
    void registerLoginCreateTransactionAndCheckDashboardAndAudit() {
        String uniqueEmail = "teste-" + UUID.randomUUID() + "@smartfinance.com";

        // 1. Registro
        RegisterRequest registerRequest = new RegisterRequest("Usuário de Teste", uniqueEmail, "SenhaForte123");
        ResponseEntity<AuthResponse> registerResponse =
                restTemplate.postForEntity("/auth/register", registerRequest, AuthResponse.class);

        assertThat(registerResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(registerResponse.getBody()).isNotNull();
        jwtToken = registerResponse.getBody().token();
        userId = registerResponse.getBody().userId();

        // 2. Login
        LoginRequest loginRequest = new LoginRequest(uniqueEmail, "SenhaForte123");
        ResponseEntity<AuthResponse> loginResponse =
                restTemplate.postForEntity("/auth/login", loginRequest, AuthResponse.class);

        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResponse.getBody()).isNotNull();
        jwtToken = loginResponse.getBody().token();

        // 3. Criação de uma despesa
        TransactionRequest transactionRequest = new TransactionRequest(
                TransactionType.EXPENSE, "Supermercado", "Alimentação",
                new BigDecimal("150.00"), LocalDate.now());

        ResponseEntity<TransactionResponse> createResponse = restTemplate.exchange(
                "/transactions", HttpMethod.POST,
                new HttpEntity<>(transactionRequest, authHeaders()), TransactionResponse.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).isNotNull();
        assertThat(createResponse.getBody().amount()).isEqualByComparingTo("150.00");

        // 4. Dashboard reflete a despesa criada
        ResponseEntity<DashboardResponse> dashboardResponse = restTemplate.exchange(
                "/dashboard", HttpMethod.GET,
                new HttpEntity<>(authHeaders()), DashboardResponse.class);

        assertThat(dashboardResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(dashboardResponse.getBody()).isNotNull();
        assertThat(dashboardResponse.getBody().despesas()).isEqualByComparingTo("150.00");

        // 5. Trilha de auditoria contém o registro e a criação da transação
        ResponseEntity<AuditLogResponse[]> auditResponse = restTemplate.exchange(
                "/audit/me", HttpMethod.GET,
                new HttpEntity<>(authHeaders()), AuditLogResponse[].class);

        assertThat(auditResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(auditResponse.getBody()).isNotNull();

        List<AuditAction> actions = List.of(auditResponse.getBody()).stream()
                .map(AuditLogResponse::action)
                .toList();

        assertThat(actions).contains(AuditAction.REGISTER, AuditAction.LOGIN, AuditAction.TRANSACTION_CREATED);
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwtToken);
        return headers;
    }
}
