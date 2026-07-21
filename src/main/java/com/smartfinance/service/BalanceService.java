package com.smartfinance.service;

import com.smartfinance.entity.TransactionType;
import com.smartfinance.repository.TransactionRepository;
import com.smartfinance.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BalanceService {

    private static final LocalDate EPOCH = LocalDate.of(1970, 1, 1);

    private final TransactionRepository transactionRepository;
    private final CurrentUserProvider currentUserProvider;

    public BigDecimal getCurrentBalance() {
        Long userId = currentUserProvider.getCurrentUserId();
        LocalDate today = LocalDate.now();
        BigDecimal income = transactionRepository.sumByUserIdAndTypeAndDateBetween(
                userId, TransactionType.INCOME, EPOCH, today);
        BigDecimal expense = transactionRepository.sumByUserIdAndTypeAndDateBetween(
                userId, TransactionType.EXPENSE, EPOCH, today);
        return income.subtract(expense);
    }

    public BigDecimal getIncomeForPeriod(LocalDate start, LocalDate end) {
        Long userId = currentUserProvider.getCurrentUserId();
        return transactionRepository.sumByUserIdAndTypeAndDateBetween(userId, TransactionType.INCOME, start, end);
    }

    public BigDecimal getExpenseForPeriod(LocalDate start, LocalDate end) {
        Long userId = currentUserProvider.getCurrentUserId();
        return transactionRepository.sumByUserIdAndTypeAndDateBetween(userId, TransactionType.EXPENSE, start, end);
    }

    public BigDecimal getSavingsForPeriod(LocalDate start, LocalDate end) {
        return getIncomeForPeriod(start, end).subtract(getExpenseForPeriod(start, end));
    }

    public BigDecimal getCurrentMonthIncome() {
        YearMonth ym = YearMonth.now();
        return getIncomeForPeriod(ym.atDay(1), ym.atEndOfMonth());
    }

    public BigDecimal getCurrentMonthExpense() {
        YearMonth ym = YearMonth.now();
        return getExpenseForPeriod(ym.atDay(1), ym.atEndOfMonth());
    }

    public BigDecimal getCurrentMonthSavings() {
        return getCurrentMonthIncome().subtract(getCurrentMonthExpense());
    }

    public BigDecimal getCurrentYearIncome() {
        LocalDate start = LocalDate.now().withDayOfYear(1);
        LocalDate end = LocalDate.now();
        return getIncomeForPeriod(start, end);
    }
}
