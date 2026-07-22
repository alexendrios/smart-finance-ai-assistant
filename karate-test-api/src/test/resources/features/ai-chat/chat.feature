Feature: Assistente Financeiro IA

Background:
    * url apiUrl
    * header Authorization = 'Bearer ' + accessToken

Scenario: Registrar gasto usando linguagem natural

    Given path '/chat'
    And request
    """
    {
      "message": "Gastei R$ 89 na farmácia ontem"
    }
    """
    When method post
    Then status 200

    And match response.reply contains 'registr'

Scenario: Chat sem autenticação retorna 403 
    * header Authorization = 'Bearer ' + ' '

    Given path '/chat'
    And request
    """
    {
      "message": "Qual meu saldo?"
    }
    """
    When method post
    Then status 403

Scenario: Mensagem vazia retorna 400

    Given path '/chat'
    And request
    """
    {
      "message": ""
    }
    """
    When method post
    Then status 400

Scenario Outline: Perguntas financeiras em linguagem natural

    Given path '/chat'
    And request
    """
    {
      "message": "<pergunta>"
    }
    """
    When method post
    Then status 200

    And match response.reply == '#string'
    And assert response.reply.length > 0

Examples:
    | pergunta                      |
    | Qual meu saldo?               |
    | Quanto gastei este mês?       |
    | Qual categoria gastou mais?   |
    | Qual foi minha maior despesa? |
    | Quanto economizei?            |

Scenario: Assistente reconhece intenção de consulta de saldo

    Given path '/chat'
    And request
    """
    {
      "message": "Qual meu saldo atual?"
    }
    """
    When method post
    Then status 200

    And match response.intent == 'CONSULTAR_SALDO'

Scenario: Assistente rejeita mensagem fora do domínio financeiro

    Given path '/chat'
    And request
    """
    {
      "message": "Qual a previsão do tempo amanhã?"
    }
    """
    When method post
    Then status 200

    And match response.intent == 'DESCONHECIDA'