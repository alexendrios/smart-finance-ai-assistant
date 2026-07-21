package com.smartfinance.tool;

import com.smartfinance.service.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Ferramenta exposta à IA para consultas de saldo, receitas, despesas e economia
 * do usuário autenticado, em diferentes períodos.
 */
@Component
@RequiredArgsConstructor
public class BalanceTool {

    private final BalanceService balanceService;

    @Tool(description = "Retorna o saldo atual (total de receitas menos despesas históricas) do usuário. Use para 'qual é meu saldo?'.")
    public BigDecimal getCurrentBalance() {
        return balanceService.getCurrentBalance();
    }

    @Tool(description = "Retorna o total de receitas do usuário em um intervalo de datas específico (formato yyyy-MM-dd).")
    public BigDecimal getIncomeForPeriod(
            @ToolParam(description = "Data inicial do período (yyyy-MM-dd)") LocalDate start,
            @ToolParam(description = "Data final do período (yyyy-MM-dd)") LocalDate end) {
        return balanceService.getIncomeForPeriod(start, end);
    }

    @Tool(description = "Retorna o total de despesas do usuário em um intervalo de datas específico (formato yyyy-MM-dd).")
    public BigDecimal getExpenseForPeriod(
            @ToolParam(description = "Data inicial do período (yyyy-MM-dd)") LocalDate start,
            @ToolParam(description = "Data final do período (yyyy-MM-dd)") LocalDate end) {
        return balanceService.getExpenseForPeriod(start, end);
    }

    @Tool(description = "Retorna a economia (receitas menos despesas) do usuário em um intervalo de datas. Use para 'quanto economizei nesse período?'.")
    public BigDecimal getSavingsForPeriod(
            @ToolParam(description = "Data inicial do período (yyyy-MM-dd)") LocalDate start,
            @ToolParam(description = "Data final do período (yyyy-MM-dd)") LocalDate end) {
        return balanceService.getSavingsForPeriod(start, end);
    }

    @Tool(description = "Retorna o total de receitas do mês atual. Use para 'quanto recebi este mês?'.")
    public BigDecimal getCurrentMonthIncome() {
        return balanceService.getCurrentMonthIncome();
    }

    @Tool(description = "Retorna o total de despesas do mês atual. Use para 'quanto gastei este mês?'.")
    public BigDecimal getCurrentMonthExpense() {
        return balanceService.getCurrentMonthExpense();
    }

    @Tool(description = "Retorna a economia do mês atual (receitas menos despesas do mês). Use para 'quanto economizei este mês?'.")
    public BigDecimal getCurrentMonthSavings() {
        return balanceService.getCurrentMonthSavings();
    }

    @Tool(description = "Retorna o total de receitas do ano atual. Use para 'quanto recebi este ano?'.")
    public BigDecimal getCurrentYearIncome() {
        return balanceService.getCurrentYearIncome();
    }
}
