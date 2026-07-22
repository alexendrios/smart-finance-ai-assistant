Feature: Transações Financeiras

Background:
    * url apiUrl
    * header Authorization = 'Bearer ' + accessToken

Scenario: Usuário registra uma despesa

    Given path '/transactions'
    And request
    """
    {
      "type": "EXPENSE",
      "description": "Gasto em medicamentos na farmácia",
      "category": "Farmácia",
      "amount": 89.90,
      "date": "2026-07-21"
    }
    """
    When method post
    Then status 201

    And match response.category == 'Farmácia'
    And match response.type == 'EXPENSE'
    And match response.amount == 89.90

    * def createdId = response.id

Scenario: Usuário registra uma receita

    Given path '/transactions'
    And request
    """
    {
      "type": "INCOME",
      "description": "Salário",
      "category": "Trabalho",
      "amount": 5000.00,
      "date": "2026-07-05"
    }
    """
    When method post
    Then status 201

    And match response.type == 'INCOME'

Scenario: Usuário lista suas transações

    Given path '/transactions'
    When method get
    Then status 200

    And match response == '#[]'

Scenario: Visualiza todas as transações

    Given path '/transactions'
    When method get
    Then status 200


Scenario: Criar transação com valor negativo retorna 400

    Given path '/transactions'
    And request
    """
    {
      "type": "EXPENSE",
      "description": "Teste inválido",
      "category": "Outros",
      "amount": -50.00,
      "date": "2026-07-21"
    }
    """
    When method post
    Then status 400

Scenario: Excluir uma transação existente

    Given path '/transactions'
    And request
    """
    {
      "type": "EXPENSE",
      "description": "Para excluir",
      "category": "Outros",
      "amount": 10.0,
      "date": "2026-07-21"
    }
    """
    When method post
    Then status 201

    * def idParaExcluir = response.id
    * url apiUrl
    * header Authorization = 'Bearer ' + accessToken
    Given path '/transactions/'+idParaExcluir
    When method delete
    Then status 204

    * url apiUrl
    * header Authorization = 'Bearer ' + accessToken
    Given path '/transactions/'+ idParaExcluir
    When method get
    Then status 404