<div align="center">

# 💰 Smart Finance AI Assistant

**Um assistente financeiro inteligente que entende linguagem natural.**

Desenvolvido com Spring Boot, Spring AI e Tool Calling, capaz de compreender comandos em texto e voz para registrar transações, consultar dados financeiros, gerar relatórios e fornecer insights personalizados.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?logo=springboot)
![Spring AI](https://img.shields.io/badge/Spring%20AI-Tool%20Calling-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-336791?logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker)
![License](https://img.shields.io/badge/license-MIT-blue)
![Status](https://img.shields.io/badge/status-fases%201--3%20conclu%C3%ADdas-brightgreen)

</div>

---

## 📌 Sumário

- [💰 Smart Finance AI Assistant](#-smart-finance-ai-assistant)
  - [📌 Sumário](#-sumário)
  - [📖 Visão Geral](#-visão-geral)
  - [💡 Por que este projeto existe](#-por-que-este-projeto-existe)
  - [🎯 Objetivos](#-objetivos)
  - [🏛 Arquitetura](#-arquitetura)
    - [Camadas da aplicação](#camadas-da-aplicação)
  - [🔄 Fluxo Completo da Aplicação](#-fluxo-completo-da-aplicação)
  - [🧠 Como o Tool Calling Funciona](#-como-o-tool-calling-funciona)
    - [Esboço de definição de uma Tool (Spring AI)](#esboço-de-definição-de-uma-tool-spring-ai)
  - [🚀 Funcionalidades](#-funcionalidades)
    - [💵 Cadastro Inteligente](#-cadastro-inteligente)
    - [📊 Consultas Inteligentes](#-consultas-inteligentes)
    - [📈 Dashboard Financeiro](#-dashboard-financeiro)
    - [📑 Relatórios](#-relatórios)
    - [🤖 Insights Gerados pela IA](#-insights-gerados-pela-ia)
    - [🎤 Processamento de Voz](#-processamento-de-voz)
  - [🛠 Ferramentas (Tools)](#-ferramentas-tools)
  - [🔐 Segurança](#-segurança)
  - [🗄 Banco de Dados](#-banco-de-dados)
  - [📂 Estrutura do Projeto](#-estrutura-do-projeto)
  - [⚙ Tecnologias](#-tecnologias)
    - [Backend](#backend)
    - [Banco](#banco)
    - [IA](#ia)
    - [Documentação](#documentação)
    - [DevOps](#devops)
    - [Testes](#testes)
  - [📡 Endpoints](#-endpoints)
    - [Dashboard](#dashboard)
    - [Transações](#transações)
    - [Relatórios](#relatórios)
  - [🧪 Testes](#-testes)
  - [📊 Roadmap](#-roadmap)
    - [✅ Fase 1](#-fase-1)
    - [🚧 Fase 2](#-fase-2)
    - [🚧 Fase 3](#-fase-3)
  - [▶ Como Executar](#-como-executar)
    - [Pré-requisitos](#pré-requisitos)
    - [Clone o projeto](#clone-o-projeto)
    - [Configure as variáveis de ambiente](#configure-as-variáveis-de-ambiente)
    - [(Opcional) Suba o banco de dados com Docker](#opcional-suba-o-banco-de-dados-com-docker)
    - [Execute a aplicação](#execute-a-aplicação)
  - [🔧 Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [🌐 Documentação da API](#-documentação-da-api)
  - [❓ Perguntas Frequentes (FAQ)](#-perguntas-frequentes-faq)
  - [🤝 Contribuindo](#-contribuindo)
  - [📄 Licença](#-licença)
  - [📚 Referências](#-referências)
  - [👨‍💻 Autor](#-autor)
  - [⭐ Destaques do Projeto](#-destaques-do-projeto)

---

## 📖 Visão Geral

O **Smart Finance AI Assistant** é um projeto desenvolvido como evolução do desafio Spring AI da **Digital Innovation One (DIO)**.

Diferente de uma API tradicional, este projeto utiliza Inteligência Artificial Generativa para permitir que o usuário interaja utilizando linguagem natural.

Ao invés de navegar por telas ou preencher formulários, basta dizer ou escrever:

> "Gastei R$ 120 no supermercado."

ou

> "Quanto economizei este mês?"

A IA interpreta a intenção do usuário, identifica os dados relevantes, escolhe automaticamente a ferramenta (Tool Calling) mais adequada e executa a operação dentro da aplicação.

O resultado é uma experiência semelhante a conversar com um assistente financeiro pessoal — sem formulários, sem menus e sem necessidade de conhecer a estrutura da API.

## 💡 Por que este projeto existe

Aplicativos financeiros tradicionais dependem de telas, campos fixos e categorias pré-definidas, o que cria fricção no registro diário de gastos. Este projeto nasce da hipótese de que **a linguagem natural é a interface mais rápida e intuitiva** para controle financeiro pessoal, especialmente quando combinada com:

- **Baixa fricção de entrada**: falar ou escrever é mais rápido que preencher formulários.
- **Contexto automático**: a IA infere categoria, data e tipo de transação a partir da frase.
- **Acessibilidade**: suporte a voz amplia o uso para pessoas com dificuldade de digitação ou leitura.
- **Extensibilidade**: novas funcionalidades podem ser adicionadas como novas *Tools*, sem alterar a interface de uso.

---

## 🎯 Objetivos

Este projeto tem como objetivos principais:

- Demonstrar a integração entre Spring Boot e Spring AI.
- Explorar o uso de Large Language Models (LLMs) em aplicações Java.
- Implementar Tool Calling para execução de funções da aplicação.
- Processar comandos em linguagem natural.
- Integrar reconhecimento de voz (Speech-to-Text).
- Persistir dados financeiros utilizando PostgreSQL.
- Expor uma API REST documentada com OpenAPI.
- Aplicar boas práticas de arquitetura limpa, SOLID e testes automatizados.
- Servir como material de estudo aberto para quem deseja aprender Spring AI na prática.

---

## 🏛 Arquitetura

```
                        Usuário

                 Texto / Voz / Áudio
                         │
                         ▼
                  REST Controller
                         │
          ┌──────────────┴──────────────┐
          │                             │
          ▼                             ▼
  Speech-to-Text                 Texto Direto
          │                             │
          └──────────────┬──────────────┘
                          ▼
               ChatClient (Spring AI)
                         │
              Prompt + Contexto + Memória
                         │
                         ▼
                  Modelo de Linguagem
                         │
                         ▼
                    Tool Calling
       ┌────────────┬────────────┬────────────┐
       │            │            │            │
       ▼            ▼            ▼            ▼
TransactionTool BalanceTool ReportTool DashboardTool
       │            │            │            │
       └────────────┴────────────┴────────────┘
                         ▼
                  Camada de Serviço
                         ▼
                 Spring Data JPA
                         ▼
                     PostgreSQL
                         │
                         ▼
                 Resposta da IA
                         │
                         ▼
               Texto ou Text-to-Speech
```

### Camadas da aplicação

| Camada | Responsabilidade |
|---|---|
| **Controller** | Recebe requisições HTTP (texto ou áudio) e delega ao ChatClient. |
| **ChatClient (Spring AI)** | Monta o prompt, injeta contexto/memória e invoca o modelo de linguagem. |
| **Tool Layer** | Conjunto de métodos Java expostos como ferramentas que a IA pode chamar. |
| **Service Layer** | Regras de negócio, validações e orquestração das operações financeiras. |
| **Repository (Spring Data JPA)** | Persistência e consultas ao banco de dados. |
| **PostgreSQL** | Armazenamento relacional dos usuários e transações. |

---

## 🔄 Fluxo Completo da Aplicação

```
Usuário
    │
    ▼
Envia texto ou áudio
    │
    ▼
Speech-to-Text (opcional)
    │
    ▼
ChatClient
    │
    ▼
Modelo de IA
    │
    ▼
Identificação da intenção
    │
    ▼
Tool Calling
    │
    ▼
Serviços da aplicação
    │
    ▼
Banco de dados
    │
    ▼
Resposta estruturada
    │
    ▼
IA gera resposta natural
    │
    ▼
Usuário
```

---

## 🧠 Como o Tool Calling Funciona

O Spring AI permite registrar métodos Java como ferramentas disponíveis para a IA. O modelo decide **quando** e **com quais parâmetros** chamar cada ferramenta, com base no prompt do usuário.

**Exemplo 1 — Cadastro de receita**

Usuário:

> "Recebi R$ 3.000 de salário."

A IA interpreta:

| Campo | Valor |
|---|---|
| Intent | Cadastrar Receita |
| Valor | 3000 |
| Categoria | Salário |
| Descrição | Salário |
| Data | Hoje |

Em seguida executa automaticamente:

```java
transactionTool.registerIncome(...)
```

**Exemplo 2 — Consulta de saldo**

Usuário:

> "Qual é meu saldo atual?"

A IA interpreta a intenção como uma consulta e chama:

```java
balanceTool.getCurrentBalance(userId);
```

Sem que o usuário precise conhecer nenhum endpoint da API, o corpo da requisição ou os nomes dos campos do banco de dados.

### Esboço de definição de uma Tool (Spring AI)

```java
@Component
public class TransactionTool {

    @Tool(description = "Registra uma nova despesa financeira do usuário")
    public TransactionResponse registerExpense(
            @ToolParam(description = "Valor da despesa") BigDecimal amount,
            @ToolParam(description = "Categoria da despesa") String category,
            @ToolParam(description = "Descrição da despesa") String description,
            @ToolParam(description = "Data da despesa") LocalDate date) {
        // lógica de persistência delegada ao service
        return transactionService.registerExpense(amount, category, description, date);
    }
}
```

---

## 🚀 Funcionalidades

### 💵 Cadastro Inteligente

Reconhecimento automático de:

- Receita
- Despesa
- Valor
- Categoria
- Descrição
- Data

**Exemplos:**

- "Gastei R$ 89 na farmácia."
- "Recebi meu salário de R$ 5.200."
- "Paguei R$ 180 de internet ontem."
- "Comprei um livro por R$ 45 no cartão."
- "Recebi R$ 250 de um freelance na sexta-feira."

### 📊 Consultas Inteligentes

A IA consegue responder perguntas como:

- Qual é meu saldo?
- Quanto gastei este mês?
- Quanto recebi este ano?
- Qual categoria teve maior gasto?
- Quais foram minhas últimas compras?
- Quanto economizei no último trimestre?
- Qual foi meu maior gasto?
- Quanto gastei a mais em relação ao mês passado?

### 📈 Dashboard Financeiro

```
GET /dashboard
```

**Resposta**

```json
{
  "saldo": 4250.50,
  "receitas": 6200.00,
  "despesas": 1949.50,
  "economia": 4250.50,
  "categoriaMaisCara": "Alimentação",
  "ultimaTransacao": "Supermercado"
}
```

### 📑 Relatórios

**Mensal**

```
GET /reports/monthly
```

Retorna:

- receitas
- despesas
- saldo
- economia
- comparação mensal
- categoria mais cara

**Anual**

```
GET /reports/yearly
```

**Por Categoria**

```
GET /reports/category
```

**Exportação**

```
GET /reports/export/csv?start=2026-07-01&end=2026-07-31
GET /reports/export/excel?start=2026-07-01&end=2026-07-31
GET /reports/export/pdf?start=2026-07-01&end=2026-07-31
```

| Formato | Status |
|---|---|
| CSV | ✅ Implementado |
| Excel (.xlsx) | ✅ Implementado (Apache POI) |
| PDF | ✅ Implementado (OpenPDF) |

### 🤖 Insights Gerados pela IA

Exemplos:

> "Você gastou 28% a mais com alimentação neste mês."

> "Sua média mensal de economia aumentou 15%."

> "Sua maior despesa continua sendo moradia."

> "Você tem gasto recorrente com assinaturas — considere revisar os serviços ativos."

### 🎤 Processamento de Voz

Fluxo:

```
Áudio
 ↓
Speech-to-Text (POST /chat/audio)
 ↓
Spring AI
 ↓
Tool Calling
 ↓
Resposta
 ↓
Text-to-Speech (POST /chat/speak, opcional)
```

Endpoints:

```
POST /chat/audio   (multipart/form-data, campo "audio")   -> transcreve e processa o comando
POST /chat/speak    { "text": "..." }                      -> retorna áudio/mpeg (MP3)
```

> ⚠️ Esses dois endpoints usam a API de áudio da OpenAI (Whisper para transcrição, TTS para síntese) e exigem a variável de ambiente `OPENAI_API_KEY`. Sem ela configurada, retornam `503 Service Unavailable` com uma mensagem explicativa — o restante da aplicação (texto, dashboard, relatórios) continua funcionando normalmente via Ollama.

---

## 🛠 Ferramentas (Tools)

| Tool | Responsabilidades |
|---|---|
| **TransactionTool** | Cadastrar receitas, cadastrar despesas, editar transações, remover transações |
| **BalanceTool** | Saldo atual, receitas, despesas, economia |
| **DashboardTool** | Indicadores consolidados, relatório mensal, categorias com maior gasto |

---

## 🔐 Segurança

A aplicação utiliza autenticação baseada em **JWT**.

Recursos protegidos (todos exceto `/auth/**`, Swagger e `/actuator/health`):

- transações (CRUD)
- dashboard
- relatórios
- chat (texto e voz)
- auditoria

Além da autenticação, os endpoints `/audit/admin/**` exigem que o usuário autenticado tenha o papel `ADMIN` (via `@PreAuthorize` e regra de URL no `SecurityConfig`). Todo novo usuário é criado com o papel `USER`; o papel `ADMIN` é atribuído ao usuário administrador criado automaticamente na inicialização (ver `AdminBootstrap`).

Fluxo:

```
Login
 ↓
JWT
 ↓
Authorization Header
 ↓
Spring Security
 ↓
API
```

> ⚠️ **Nota:** mantenha o `JWT_SECRET` fora do controle de versão. Utilize variáveis de ambiente ou um cofre de segredos (Vault, AWS Secrets Manager, etc.) em ambientes de produção.

### Auditoria

Toda ação sensível (login, cadastro, criação/edição/remoção de transações e mensagens de chat) gera um registro em `audit_logs`, com usuário, IP de origem e horário. O usuário autenticado pode consultar seu próprio histórico em `GET /audit/me`. A gravação de auditoria roda em uma transação isolada, garantindo que uma falha nesse registro nunca impeça a operação de negócio original.

---

## 🗄 Banco de Dados

Modelo simplificado:

```
User
│
├── id
├── name
├── email
├── password
└── role (USER | ADMIN)

Transaction
│
├── id
├── type
├── description
├── category
├── amount
├── date
└── user_id

AuditLog
│
├── id
├── action
├── user_id
├── user_email
├── details
├── ip_address
└── timestamp
```

As migrações de schema são versionadas com **Flyway** (`V1__init_schema.sql`, `V2__create_audit_logs.sql`, `V3__add_user_role.sql`), garantindo consistência entre ambientes de desenvolvimento, teste e produção.

---

## 📂 Estrutura do Projeto

```
src
└── main
    ├── java
    │   └── com.smartfinance
    │       ├── config
    │       ├── controller
    │       ├── dto
    │       ├── entity
    │       ├── exception
    │       ├── mapper
    │       ├── repository
    │       ├── security
    │       ├── service
    │       │   ├── ai
    │       │   ├── speech
    │       │   ├── report
    │       │   └── dashboard
    │       ├── tool
    │       └── util
    │
    └── resources
        ├── application.yml
        └── db
            └── migration
```

---

## ⚙ Tecnologias

### Backend

- Java 21
- Spring Boot 3
- Spring AI
- Spring MVC
- Spring Validation
- Spring Security
- JWT
- Spring Data JPA
- Hibernate

### Banco

- PostgreSQL
- Flyway

### IA

- Spring AI
- ChatClient
- Tool Calling
- OpenAI (ou outro provedor compatível)

### Documentação

- OpenAPI
- Swagger UI

### DevOps

- Docker
- Docker Compose
- Maven

### Testes

- JUnit 5
- Mockito
- Testcontainers
- Spring Boot Test

---

## 📡 Endpoints

### Dashboard

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/dashboard` | Retorna indicadores financeiros consolidados |

### Transações

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/transactions` | Cria uma nova transação (receita ou despesa) |
| `GET` | `/transactions` | Lista todas as transações do usuário |
| `GET` | `/transactions/{id}` | Retorna os detalhes de uma transação específica |
| `PUT` | `/transactions/{id}` | Atualiza uma transação existente |
| `DELETE` | `/transactions/{id}` | Remove uma transação |

**Exemplo de requisição:**

```http
POST /transactions
Content-Type: application/json
Authorization: Bearer <token>

{
  "type": "EXPENSE",
  "description": "Supermercado",
  "category": "Alimentação",
  "amount": 120.00,
  "date": "2026-07-18"
}
```

### Relatórios

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/reports/monthly` | Relatório financeiro do mês atual |
| `GET` | `/reports/yearly` | Relatório financeiro do ano atual |
| `GET` | `/reports/category` | Relatório agrupado por categoria |
| `GET` | `/reports/export/csv` | Exporta as transações do período em CSV |
| `GET` | `/reports/export/excel` | Exporta as transações do período em Excel (.xlsx) |
| `GET` | `/reports/export/pdf` | Exporta as transações do período em PDF |

### Chat / Voz

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/chat` | Envia um comando em texto para o assistente de IA |
| `POST` | `/chat/audio` | Envia um áudio (multipart, campo `audio`), transcreve e processa o comando |
| `POST` | `/chat/speak` | Converte um texto em áudio MP3 (Text-to-Speech) |

### Auditoria

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/audit/me` | Histórico de ações do usuário autenticado (login, transações, chat) |
| `GET` | `/audit/admin/logs` | **(ADMIN)** Histórico de auditoria de todos os usuários, paginado e filtrável por `action` e `userEmail` |
| `GET` | `/audit/admin/users` | **(ADMIN)** Visão geral de todos os usuários cadastrados (sem dados sensíveis) |

---

## 🧪 Testes

O projeto contempla:

- Teste de contexto (`SmartFinanceApplicationTests`) com Postgres real via Testcontainers
- Teste de integração ponta a ponta (`TransactionFlowIntegrationTest`): registro → login → criação de transação → dashboard → auditoria, também via Testcontainers

Para executar a suíte completa de testes (requer Docker disponível, usado pelo Testcontainers):

```bash
mvn test
```

Para gerar o relatório de cobertura (caso o JaCoCo esteja configurado):

```bash
mvn verify
```

---

## 📊 Roadmap

### ✅ Fase 1

- Projeto Base
- Spring AI
- ChatClient
- Tool Calling

### ✅ Fase 2

- Dashboard
- Relatórios (mensal, anual, por categoria)
- Exportação de relatórios em CSV
- Speech-to-Text (transcrição de comandos de voz)
- Text-to-Speech (respostas da IA em áudio)

### ✅ Fase 3

- Docker (aplicação + PostgreSQL + Ollama via Docker Compose)
- Swagger / OpenAPI
- Testcontainers (teste de integração ponta a ponta com Postgres real)
- Auditoria (trilha de ações sensíveis: login, cadastro, transações, chat)

### ✅ Fase 4

- Exportação de relatórios em PDF (OpenPDF) e Excel (Apache POI)
- Painel administrativo de auditoria (`/audit/admin/logs`, paginado e filtrável por ação/e-mail) e visão de todos os usuários (`/audit/admin/users`), restritos a usuários com papel `ADMIN`
- Testes automatizados adicionais para os endpoints de voz (`/chat/audio` e `/chat/speak`), cobrindo sucesso, provedor não configurado e validação de entrada

### 🚧 Próximos passos

- Painel administrativo com interface web (hoje a auditoria de todos os usuários é exposta apenas via API REST)
- Notificações proativas (ex.: alertas de gastos acima da média)
- Suporte a múltiplas moedas

---

## ▶ Como Executar

### Pré-requisitos

**Opção A — tudo via Docker (recomendado):**

- Docker e Docker Compose

**Opção B — execução local:**

- Java 21
- Maven 3.9+
- Docker (para subir PostgreSQL e/ou Ollama)
- [Ollama](https://ollama.com) instalado localmente, com o modelo `llama3.2` disponível (`ollama pull llama3.2`)

> A funcionalidade de chat em texto/voz com Tool Calling roda sobre **Ollama** (modelo local, sem custo de API). A `OPENAI_API_KEY` só é necessária se você quiser habilitar os endpoints de voz (`/chat/audio` e `/chat/speak`), que usam Whisper/TTS da OpenAI.

### Clone o projeto

```bash
git clone https://github.com/seu-usuario/smart-finance-ai-assistant.git

cd smart-finance-ai-assistant
```

### Configure as variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto com base no exemplo abaixo. **Nunca faça commit desse arquivo** (ele já está no `.gitignore`).

```
DATABASE_URL=jdbc:postgresql://localhost:5432/smartfinance
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=postgres
JWT_SECRET=troque-por-uma-chave-secreta-forte
JWT_EXPIRATION_MS=86400000
SERVER_PORT=8080

# Opcional — apenas para habilitar /chat/audio e /chat/speak
OPENAI_API_KEY=
```

### Opção A — Subir tudo com Docker Compose

Sobe PostgreSQL, Ollama e a aplicação em containers:

```bash
docker compose up -d --build
```

Na primeira execução, baixe o modelo dentro do container do Ollama:

```bash
docker exec -it smartfinance-ollama ollama pull llama3.2
```

### Opção B — Banco via Docker, aplicação local

```bash
docker compose up -d postgres
ollama pull llama3.2   # se ainda não tiver o modelo
mvn spring-boot:run
```

A aplicação estará disponível em `http://localhost:8080`.

---

## 🔧 Variáveis de Ambiente

| Variável | Descrição | Obrigatória |
|---|---|---|
| `DATABASE_URL` | URL de conexão JDBC com o PostgreSQL | ✅ |
| `DATABASE_USERNAME` | Usuário do banco de dados | ✅ |
| `DATABASE_PASSWORD` | Senha do banco de dados | ✅ |
| `JWT_SECRET` | Chave secreta usada para assinar os tokens JWT | ✅ |
| `JWT_EXPIRATION_MS` | Validade do token JWT em milissegundos | ❌ (padrão: 86400000) |
| `SERVER_PORT` | Porta HTTP da aplicação | ❌ (padrão: 8080) |
| `OPENAI_API_KEY` | Chave da OpenAI, usada apenas por `/chat/audio` e `/chat/speak` (Whisper/TTS) | ❌ |
| `OPENAI_STT_MODEL` | Modelo de transcrição da OpenAI | ❌ (padrão: whisper-1) |
| `OPENAI_TTS_MODEL` | Modelo de síntese de voz da OpenAI | ❌ (padrão: tts-1) |
| `OPENAI_TTS_VOICE` | Voz usada na síntese de voz | ❌ (padrão: alloy) |

---

## 🌐 Documentação da API

Após iniciar a aplicação:

**Swagger UI**

```
http://localhost:8080/swagger-ui.html
```

**OpenAPI**

```
http://localhost:8080/v3/api-docs
```

---

## ❓ Perguntas Frequentes (FAQ)

**A aplicação funciona sem uma chave de API de LLM?**
Sim. O chat em texto e o Tool Calling rodam sobre **Ollama**, um modelo de linguagem local, sem necessidade de chave de API. Uma `OPENAI_API_KEY` só é necessária se você quiser usar os endpoints de voz (`/chat/audio` e `/chat/speak`).

**É possível trocar o provedor de IA?**
Sim. O Spring AI foi desenhado para abstrair o provedor, permitindo trocar entre diferentes modelos compatíveis (Ollama, OpenAI, Anthropic, etc.) com poucas alterações de configuração.

**O reconhecimento de voz já está implementado?**
Sim. Os endpoints `POST /chat/audio` (Speech-to-Text) e `POST /chat/speak` (Text-to-Speech) já estão implementados e usam a API de áudio da OpenAI. Eles exigem `OPENAI_API_KEY`; sem essa variável configurada, retornam `503` com uma mensagem explicativa.

**Posso usar outro banco de dados além do PostgreSQL?**
O projeto é construído sobre Spring Data JPA, então é tecnicamente possível migrar para outro banco relacional, mas isso não é o foco atual do projeto.

---

## 🤝 Contribuindo

Contribuições são bem-vindas! Para colaborar:

1. Faça um fork do projeto.
2. Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3. Faça suas alterações seguindo os padrões de código do projeto.
4. Adicione ou atualize os testes relacionados à sua alteração.
5. Execute a suíte de testes localmente (`mvn test`).
6. Faça commit das mudanças com mensagens claras e descritivas.
7. Envie um Pull Request explicando o que foi alterado e por quê.

Sugestões de melhoria, relatos de bugs e ideias para novas *Tools* também podem ser compartilhados através das *Issues* do repositório.

---

## 📄 Licença

Este projeto está disponível para fins de estudo e aprendizado. Caso deseje utilizá-lo em produção, avalie e defina uma licença adequada (ex.: MIT) antes da publicação.

---

## 📚 Referências

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring AI](https://spring.io/projects/spring-ai)
- [Spring Security](https://spring.io/projects/spring-security)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [PostgreSQL](https://www.postgresql.org/)
- [OpenAPI](https://www.openapis.org/)
- [Docker](https://www.docker.com/)
- [JUnit 5](https://junit.org/junit5/)
- [Testcontainers](https://testcontainers.com/)
- [Digital Innovation One (DIO)](https://www.dio.me/)

---

## 👨‍💻 Autor

Desenvolvido como projeto de estudos para aprofundar conhecimentos em Spring Boot, Spring AI, LLMs, Tool Calling, Arquitetura de Software, APIs REST e Inteligência Artificial aplicada ao desenvolvimento de aplicações corporativas.

---

## ⭐ Destaques do Projeto

- 🤖 Assistente financeiro baseado em IA
- 💬 Comandos em linguagem natural
- 🧠 Tool Calling com Spring AI
- 🎙️ Suporte a voz (Speech-to-Text e Text-to-Speech)
- 📊 Dashboard financeiro inteligente
- 📑 Relatórios personalizados
- 🔐 Segurança com JWT
- 🐳 Docker e PostgreSQL
- 📖 API documentada com OpenAPI/Swagger
- 🧪 Testes automatizados (JUnit, Mockito e Testcontainers)
- 🚀 Arquitetura escalável e preparada para evolução futura

<div align="center">

**Se este projeto foi útil para os seus estudos, considere deixar uma ⭐!**

</div>
