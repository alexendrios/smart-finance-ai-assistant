package com.smartfinance.tool;

import com.smartfinance.dto.TransactionDtos.TransactionResponse;
import com.smartfinance.entity.TransactionType;
import com.smartfinance.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Ferramenta exposta à IA para operações de cadastro e manutenção de transações
 * financeiras (receitas e despesas). O modelo escolhe automaticamente o método
 * adequado com base na intenção identificada na mensagem do usuário.
 */
@Component
@RequiredArgsConstructor
public class TransactionTool {

    private final TransactionService transactionService;

    @Tool(description = """
            Registra uma nova RECEITA (dinheiro recebido) para o usuário autenticado.
            Use quando o usuário mencionar que recebeu, ganhou ou faturou algum valor.
            """)
    public TransactionResponse registerIncome(
            @ToolParam(description = "Valor recebido, em reais, ex: 3000.00") BigDecimal amount,
            @ToolParam(description = "Categoria da receita, ex: Salário, Freelance, Investimentos") String category,
            @ToolParam(description = "Breve descrição da receita") String description,
            @ToolParam(description = "Data em que o valor foi recebido (formato ISO yyyy-MM-dd). Use a data de hoje se não informado.")
            LocalDate date) {
        return transactionService.registerIncome(amount, category, description, date);
    }

    @Tool(description = """
            Registra uma nova DESPESA (dinheiro gasto) para o usuário autenticado.
            Use quando o usuário mencionar que gastou, pagou ou comprou algo.
            """)
    public TransactionResponse registerExpense(
            @ToolParam(description = "Valor gasto, em reais, ex: 89.90") BigDecimal amount,
            @ToolParam(description = "Categoria da despesa, ex: Alimentação, Transporte, Moradia, Saúde, Lazer") String category,
            @ToolParam(description = "Breve descrição da despesa") String description,
            @ToolParam(description = "Data em que o gasto ocorreu (formato ISO yyyy-MM-dd). Use a data de hoje se não informado.")
            LocalDate date) {
        return transactionService.registerExpense(amount, category, description, date);
    }

    @Tool(description = "Lista as transações mais recentes do usuário autenticado, útil para responder 'quais foram minhas últimas compras'.")
    public List<TransactionResponse> listRecentTransactions() {
        return transactionService.findRecent();
    }

    @Tool(description = "Remove uma transação específica pelo seu identificador (id).")
    public void deleteTransaction(@ToolParam(description = "Identificador da transação a ser removida") Long id) {
        transactionService.delete(id);
    }

    @Tool(description = "Atualiza uma transação existente pelo seu identificador (id), sobrescrevendo todos os campos informados.")
    public TransactionResponse updateTransaction(
            @ToolParam(description = "Identificador da transação a ser atualizada") Long id,
            @ToolParam(description = "Tipo da transação: INCOME (receita) ou EXPENSE (despesa)") TransactionType type,
            @ToolParam(description = "Nova descrição") String description,
            @ToolParam(description = "Nova categoria") String category,
            @ToolParam(description = "Novo valor") BigDecimal amount,
            @ToolParam(description = "Nova data (yyyy-MM-dd)") LocalDate date) {
        return transactionService.update(id, new com.smartfinance.dto.TransactionDtos.TransactionRequest(
                type, description, category, amount, date));
    }
}
