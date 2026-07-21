package com.smartfinance.tool;

import com.smartfinance.dto.FinanceDtos.CategoryReportItem;
import com.smartfinance.dto.FinanceDtos.DashboardResponse;
import com.smartfinance.dto.FinanceDtos.MonthlyReportResponse;
import com.smartfinance.service.dashboard.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DashboardTool {

    private final DashboardService dashboardService;

    @Tool(description = """
            Retorna um resumo financeiro consolidado contendo:
            saldo atual, receitas, despesas, economia,
            categoria com maior gasto e última transação.
            Use quando o usuário perguntar sobre resumo financeiro geral.
            """)
    public DashboardResponse getDashboardSummary() {
        return dashboardService.buildDashboard();
    }

    @Tool(description = """
            Retorna o relatório financeiro do mês atual.
            Inclui totais de receitas, despesas e categorias
            ordenadas pelos maiores gastos.
            Use quando o usuário perguntar sobre gastos mensais
            ou categoria que mais consumiu dinheiro.
            """)
    public MonthlyReportResponse getMonthlyReport() {
        return dashboardService.buildMonthlyReport();
    }

    @Tool(description = """
            Retorna as categorias de despesas do mês atual
            ordenadas do maior para o menor gasto.
            Use para identificar onde o usuário gastou mais.
            """)
    public List<CategoryReportItem> getTopExpenseCategories() {
        return dashboardService
                .buildMonthlyReport()
                .topCategories();
    }
}