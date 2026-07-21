package com.smartfinance.service.dashboard;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smartfinance.dto.FinanceDtos.CategoryReportItem;
import com.smartfinance.dto.FinanceDtos.DashboardResponse;
import com.smartfinance.dto.FinanceDtos.MonthlyReportResponse;
import com.smartfinance.entity.Transaction;
import com.smartfinance.entity.TransactionType;
import com.smartfinance.repository.TransactionRepository;
import com.smartfinance.service.BalanceService;
import com.smartfinance.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final BalanceService balanceService;
    private final TransactionRepository transactionRepository;
    private final CurrentUserProvider currentUserProvider;

    public DashboardResponse buildDashboard() {
        Long userId = currentUserProvider.getCurrentUserId();
        YearMonth currentMonth = YearMonth.now();

        BigDecimal saldo = balanceService.getCurrentBalance();
        BigDecimal receitas = balanceService.getCurrentMonthIncome();
        BigDecimal despesas = balanceService.getCurrentMonthExpense();
        BigDecimal economia = receitas.subtract(despesas);

        List<TransactionRepository.CategoryTotal> categoryTotals = transactionRepository
                .findExpenseTotalsByCategory(userId, currentMonth.atDay(1), currentMonth.atEndOfMonth());

        String categoriaMaisCara = categoryTotals.isEmpty() ? "N/A" : categoryTotals.get(0).getCategory();

        String ultimaTransacao = transactionRepository
                .findTop10ByUserIdOrderByDateDescCreatedAtDesc(userId).stream()
                .findFirst()
                .map(t -> t.getDescription())
                .orElse("N/A");

        return new DashboardResponse(saldo, receitas, despesas, economia, categoriaMaisCara, ultimaTransacao);
    }

    public MonthlyReportResponse buildMonthlyReport() {
        Long userId = currentUserProvider.getCurrentUserId();
        YearMonth currentMonth = YearMonth.now();

        BigDecimal receitas = balanceService.getCurrentMonthIncome();
        BigDecimal despesas = balanceService.getCurrentMonthExpense();
        BigDecimal saldo = receitas.subtract(despesas);

        List<CategoryReportItem> topCategories = transactionRepository
                .findExpenseTotalsByCategory(userId, currentMonth.atDay(1), currentMonth.atEndOfMonth())
                .stream()
                .map(c -> new CategoryReportItem(c.getCategory(), c.getTotal()))
                .limit(5)
                .toList();

        return new MonthlyReportResponse(
                currentMonth.getYear(), currentMonth.getMonthValue(), receitas, despesas, saldo, topCategories);
    }

    public List<CategoryReportItem> buildCategoryReport(LocalDate start, LocalDate end) {
        Long userId = currentUserProvider.getCurrentUserId();
        return transactionRepository.findExpenseTotalsByCategory(userId, start, end).stream()
                .map(c -> new CategoryReportItem(c.getCategory(), c.getTotal()))
                .toList();
    }

    public MonthlyReportResponse buildYearlyReport() {
        Long userId = currentUserProvider.getCurrentUserId();
        int year = LocalDate.now().getYear();
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);

        BigDecimal receitas = balanceService.getIncomeForPeriod(start, end);
        BigDecimal despesas = balanceService.getExpenseForPeriod(start, end);
        BigDecimal saldo = receitas.subtract(despesas);

        List<CategoryReportItem> topCategories = transactionRepository
                .findExpenseTotalsByCategory(userId, start, end).stream()
                .map(c -> new CategoryReportItem(c.getCategory(), c.getTotal()))
                .limit(5)
                .toList();

        // month = 0 sinaliza que o relatório é anual, não mensal
        return new MonthlyReportResponse(year, 0, receitas, despesas, saldo, topCategories);
    }

    /**
     * Gera um CSV (delimitado por ';', compatível com Excel em pt-BR) com
     * todas as transações do usuário no período informado.
     */
    public String buildTransactionsCsv(LocalDate start, LocalDate end) {
        Long userId = currentUserProvider.getCurrentUserId();

        List<Transaction> transactions = transactionRepository
                .findByUserIdAndDateBetweenOrderByDateDesc(userId, start, end);

        StringBuilder csv = new StringBuilder("Data;Tipo;Categoria;Descricao;Valor\n");

        for (Transaction t : transactions) {
            csv.append(t.getDate()).append(';')
                    .append(t.getType()).append(';')
                    .append(sanitizeCsvField(t.getCategory())).append(';')
                    .append(sanitizeCsvField(t.getDescription())).append(';')
                    .append(t.getAmount())
                    .append('\n');
        }

        return csv.toString();
    }

    private String sanitizeCsvField(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(";", ",").replace("\n", " ");
    }

    /**
     * Gera um relatório em Excel (.xlsx) com todas as transações do usuário
     * no período informado, incluindo um resumo de totais no topo da planilha.
     */
    public byte[] buildTransactionsExcel(LocalDate start, LocalDate end) {
        Long userId = currentUserProvider.getCurrentUserId();
        List<Transaction> transactions = transactionRepository
                .findByUserIdAndDateBetweenOrderByDateDesc(userId, start, end);

        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Transações");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            CellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);

            int rowIdx = 0;

            Row titleRow = sheet.createRow(rowIdx++);
            titleRow.createCell(0).setCellValue("Relatório de Transações");
            titleRow.getCell(0).setCellStyle(titleStyle);

            Row periodRow = sheet.createRow(rowIdx++);
            periodRow.createCell(0).setCellValue("Período: " + start + " a " + end);

            BigDecimal totalReceitas = transactions.stream()
                    .filter(t -> t.getType() == TransactionType.INCOME)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalDespesas = transactions.stream()
                    .filter(t -> t.getType() == TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Row incomeRow = sheet.createRow(rowIdx++);
            incomeRow.createCell(0).setCellValue("Total de Receitas");
            incomeRow.createCell(1).setCellValue(totalReceitas.doubleValue());

            Row expenseRow = sheet.createRow(rowIdx++);
            expenseRow.createCell(0).setCellValue("Total de Despesas");
            expenseRow.createCell(1).setCellValue(totalDespesas.doubleValue());

            Row balanceRow = sheet.createRow(rowIdx++);
            balanceRow.createCell(0).setCellValue("Saldo do Período");
            balanceRow.createCell(1).setCellValue(totalReceitas.subtract(totalDespesas).doubleValue());

            rowIdx++; // linha em branco

            String[] headers = {"Data", "Tipo", "Categoria", "Descrição", "Valor"};
            Row headerRow = sheet.createRow(rowIdx++);
            for (int i = 0; i < headers.length; i++) {
                var cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            for (Transaction t : transactions) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(t.getDate().toString());
                row.createCell(1).setCellValue(t.getType().name());
                row.createCell(2).setCellValue(t.getCategory());
                row.createCell(3).setCellValue(t.getDescription());
                row.createCell(4).setCellValue(t.getAmount().doubleValue());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao gerar relatório em Excel", ex);
        }
    }

    /**
     * Gera um relatório em PDF com todas as transações do usuário no
     * período informado, incluindo um resumo de totais no topo do documento.
     */
    public byte[] buildTransactionsPdf(LocalDate start, LocalDate end) {
        Long userId = currentUserProvider.getCurrentUserId();
        List<Transaction> transactions = transactionRepository
                .findByUserIdAndDateBetweenOrderByDateDesc(userId, start, end);

        BigDecimal totalReceitas = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDespesas = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldo = totalReceitas.subtract(totalDespesas);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 54, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, java.awt.Color.WHITE);

            Paragraph title = new Paragraph("Relatório de Transações", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph period = new Paragraph(
                    "Período: " + start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " a "
                            + end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), normalFont);
            period.setAlignment(Element.ALIGN_CENTER);
            period.setSpacingAfter(16);
            document.add(period);

            Paragraph summaryTitle = new Paragraph("Resumo do Período", sectionFont);
            summaryTitle.setSpacingAfter(6);
            document.add(summaryTitle);

            document.add(new Paragraph("Total de Receitas: R$ " + totalReceitas.setScale(2), normalFont));
            document.add(new Paragraph("Total de Despesas: R$ " + totalDespesas.setScale(2), normalFont));
            Paragraph balanceParagraph = new Paragraph("Saldo do Período: R$ " + saldo.setScale(2), normalFont);
            balanceParagraph.setSpacingAfter(16);
            document.add(balanceParagraph);

            PdfPTable table = new PdfPTable(new float[]{2f, 1.4f, 2f, 3f, 1.6f});
            table.setWidthPercentage(100);

            for (String headerText : new String[]{"Data", "Tipo", "Categoria", "Descrição", "Valor (R$)"}) {
                PdfPCell cell = new PdfPCell(new com.lowagie.text.Phrase(headerText, headerFont));
                cell.setBackgroundColor(new java.awt.Color(0, 77, 64));
                cell.setPadding(6);
                table.addCell(cell);
            }

            for (Transaction t : transactions) {
                table.addCell(new PdfPCell(new com.lowagie.text.Phrase(t.getDate().toString(), normalFont)));
                table.addCell(new PdfPCell(new com.lowagie.text.Phrase(t.getType().name(), normalFont)));
                table.addCell(new PdfPCell(new com.lowagie.text.Phrase(t.getCategory(), normalFont)));
                table.addCell(new PdfPCell(new com.lowagie.text.Phrase(t.getDescription(), normalFont)));
                table.addCell(new PdfPCell(new com.lowagie.text.Phrase(t.getAmount().setScale(2).toString(), normalFont)));
            }

            document.add(table);
            document.close();

            return out.toByteArray();
        } catch (DocumentException | java.io.IOException ex) {
            throw new IllegalStateException("Falha ao gerar relatório em PDF", ex);
        }
    }
}
