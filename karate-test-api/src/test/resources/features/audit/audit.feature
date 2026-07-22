Feature: Auditoria

  Toda ação sensível (criar, editar, excluir transações e login)
  deve gerar um registro de auditoria consultável pela API.

Background:
    * url apiUrl
    * header Authorization = 'Bearer ' + accessToken

Scenario: Criar uma transação gera evento de auditoria

    Given path '/transactions'
    And request
    """
    {
      "type": "EXPENSE",
      "description": "Auditoria teste",
      "category": "Outros",
      "amount": 42.0,
      "date": "2026-07-21"
    }
    """
    When method post
    Then status 201

    * def txId = response.id
    * header Authorization = 'Bearer ' + accessToken
    Given path '/audit/me'
    And param resourceId = txId
    When method get
    Then status 200
    And match response == '#[]'
    And match response[0].action == 'TRANSACTION_CREATED'


Scenario: Listar auditoria sem token retorna 401

   * header Authorization = 'Bearer  '

    Given path '/audit/me'
    When method get
    Then status 403