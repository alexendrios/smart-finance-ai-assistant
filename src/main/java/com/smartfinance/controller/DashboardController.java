package com.smartfinance.controller;

import com.smartfinance.dto.FinanceDtos.CategoryReportItem;
import com.smartfinance.dto.FinanceDtos.DashboardResponse;
import com.smartfinance.dto.FinanceDtos.MonthlyReportResponse;
import com.smartfinance.service.dashboard.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Dashboard e Relatórios", description = "Indicadores financeiros consolidados")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard() {
        return ResponseEntity.ok(dashboardService.buildDashboard());
    }

    @GetMapping("/reports/monthly")
    public ResponseEntity<MonthlyReportResponse> getMonthlyReport() {
        return ResponseEntity.ok(dashboardService.buildMonthlyReport());
    }

    @GetMapping("/reports/yearly")
    public ResponseEntity<MonthlyReportResponse> getYearlyReport() {
        return ResponseEntity.ok(dashboardService.buildYearlyReport());
    }

    @GetMapping("/reports/category")
    public ResponseEntity<List<CategoryReportItem>> getCategoryReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        YearMonth currentMonth = YearMonth.now();
        LocalDate effectiveStart = start != null ? start : currentMonth.atDay(1);
        LocalDate effectiveEnd = end != null ? end : currentMonth.atEndOfMonth();

        return ResponseEntity.ok(dashboardService.buildCategoryReport(effectiveStart, effectiveEnd));
    }

    @GetMapping("/reports/export/csv")
    public ResponseEntity<String> exportCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        YearMonth currentMonth = YearMonth.now();
        LocalDate effectiveStart = start != null ? start : currentMonth.atDay(1);
        LocalDate effectiveEnd = end != null ? end : currentMonth.atEndOfMonth();

        String csv = dashboardService.buildTransactionsCsv(effectiveStart, effectiveEnd);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("transacoes.csv").build().toString())
                .body(csv);
    }

    @GetMapping("/reports/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        YearMonth currentMonth = YearMonth.now();
        LocalDate effectiveStart = start != null ? start : currentMonth.atDay(1);
        LocalDate effectiveEnd = end != null ? end : currentMonth.atEndOfMonth();

        byte[] excel = dashboardService.buildTransactionsExcel(effectiveStart, effectiveEnd);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("transacoes.xlsx").build().toString())
                .body(excel);
    }

    @GetMapping("/reports/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        YearMonth currentMonth = YearMonth.now();
        LocalDate effectiveStart = start != null ? start : currentMonth.atDay(1);
        LocalDate effectiveEnd = end != null ? end : currentMonth.atEndOfMonth();

        byte[] pdf = dashboardService.buildTransactionsPdf(effectiveStart, effectiveEnd);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("transacoes.pdf").build().toString())
                .body(pdf);
    }
}
