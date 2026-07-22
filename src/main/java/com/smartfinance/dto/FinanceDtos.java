package com.smartfinance.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.List;

public class FinanceDtos {

    public record DashboardResponse(
            BigDecimal saldo,
            BigDecimal receitas,
            BigDecimal despesas,
            BigDecimal economia,
            String categoriaMaisCara,
            String ultimaTransacao
    ) {}

    public record CategoryReportItem(
            String category,
            BigDecimal total
    ) {}

    public record MonthlyReportResponse(
            int year,
            int month,
            BigDecimal receitas,
            BigDecimal despesas,
            BigDecimal saldo,
            List<CategoryReportItem> topCategories
    ) {}

    public record ChatRequest(
            @NotBlank(message = "A mensagem não pode estar vazia") String message
    ) {}

    public record ChatResponse(
                    String intent,
                    String reply) {
    }

    public record TextToSpeechRequest(
            @NotBlank(message = "O texto não pode estar vazio") String text
    ) {}
}
