# smart-finance-api-tests

Suite de testes de API (BDD, Karate DSL) para o **Smart Finance AI Assistant**.

Este projeto é **independente** do backend: não conhece `Controller`,
`Service` ou `Repository`, não sobe contexto Spring, apenas consome a API
via HTTP como um cliente real faria.

## Estrutura

```
smart-finance-api-tests
├── pom.xml
├── README.md
└── src/test
    ├── java/api/ApiRunnerTest.java      # runner JUnit5
    └── resources
        ├── karate-config.js            # config por ambiente
        └── features
            ├── authentication/login.feature
            ├── dashboard/dashboard.feature
            ├── transactions/transactions.feature
            ├── reports/reports.feature
            ├── ai-chat/chat.feature
            └── audit/audit.feature
```

## Pré-requisitos

- Java 17+
- Maven 3.9+
- A Smart Finance API rodando e acessível na URL do ambiente escolhido

## Como rodar

```bash
# ambiente local (padrão), API em http://localhost:8080
mvn test

# homologação
mvn test -Dkarate.env=hml

# smoke em produção (somente cenários com @smoke)
mvn test -Dkarate.env=prod -Dtest=ApiRunnerTest#testSmoke
```

Sobrescrever usuário de teste sem editar código:

```bash
mvn test -Dtest.user.email=outro@test.com -Dtest.user.password=senha123
```

## Relatórios

Após `mvn test`, o relatório HTML do Karate fica em:

```
target/karate-reports/karate-summary.html
```

## Convenções adotadas

- Cada pasta de `features/` corresponde a um domínio de negócio (não a uma
  classe Java).
- O login não é repetido manualmente em cada feature: todas chamam
  `login.feature@getToken` via `call read(...)`, então o token vive num
  único lugar.
- Cenários que só devem rodar em produção usam a tag `@smoke`.
- Nenhum arquivo `.feature` importa classes do backend — se isso um dia
  acontecer, é sinal de que o teste deixou de ser "caixa-preta".

## CI

Pode ser plugado direto em Jenkins/GitHub Actions rodando `mvn test
-Dkarate.env=hml` a cada PR, e `mvn test -Dkarate.env=prod
-Dtest=ApiRunnerTest#testSmoke` após deploy em produção.
