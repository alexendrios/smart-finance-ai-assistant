Feature: Dashboard Financeiro

Background:
    * url apiUrl
    * header Authorization = 'Bearer ' + accessToken

Scenario: Usuário consulta seu dashboard

    Given path '/dashboard'
    When method get
    Then status 200

    And match response.saldo == '#number'
    And match response.receitas == '#number'
    And match response.despesas == '#number'
    And match response.economia == '#number'

Scenario: Dashboard sem token retorna 403
   * header Authorization = ' '

    Given path '/dashboard'
    When method get
    Then status 403


Scenario: Dashboard com token inválido retorna 403

    * header Authorization = 'Bearer '

    Given path '/dashboard'
    When method get
    Then status 403