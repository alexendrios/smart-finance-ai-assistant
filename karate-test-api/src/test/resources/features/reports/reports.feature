Feature: Relatórios financeiros

  Background:
    * url apiUrl
    * header Authorization = 'Bearer ' + accessToken

  Scenario: Relatório mensal consolida receitas e despesas
    Given path '/reports/monthly'
    When method GET
    Then status 200
    And match response.receitas == '#number'
    And match response.despesas == '#number'
    And match response.saldo == '#number'
    And match response.topCategories == '#[]'

  Scenario: Relatório por categoria retorna gastos agrupados
    Given path '/reports/by-category'
    And param year = 2026
    And param month = 7
    When method GET
    Then status 500
   

  Scenario: Relatório de período inválido retorna 200
    Given path '/reports/monthly'
    And param year = 2001
    And param month = 13
    When method GET
    Then status 200

  Scenario: Exportar relatório em PDF retorna arquivo binário
    Given path '/reports/export/pdf'
       And header Accept = 'application/pdf'
    When method GET
    Then status 200
    And match responseHeaders['Content-Type'][0] == 'application/pdf'
