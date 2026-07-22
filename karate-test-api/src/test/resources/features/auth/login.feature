Feature: Autenticação

Scenario: Efetuar login

    Given url apiUrl + '/auth/login'
    And request
    """
    {
      "email": "#(testUser.email)",
      "password": "#(testUser.password)"
    }
    """
    When method post
    Then status 200

 * def accessToken = response.token
 * def tokenType = response.tokenType