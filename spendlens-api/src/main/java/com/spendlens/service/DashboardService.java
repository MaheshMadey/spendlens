package com.spendlens.service;

import com.spendlens.domain.Budget;
import com.spendlens.domain.Transaction;
import com.spendlens.dto.response.DashboardResponse;
import com.spendlens.repository.BudgetRepository;
import com.spendlens.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public DashboardService(TransactionRepository transactionRepository,
                             BudgetRepository budgetRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(UUID userId, YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        List<Transaction> transactions = transactionRepository
                .findByUserIdAndTxDateBetween(userId, start, end);

        List<Transaction> debits = transactions.stream()
                .filter(t -> "DEBIT".equals(t.getTxType()))
                .toList();

        BigDecimal total = debits.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> byCategory = debits.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getCategory() != null ? t.getCategory().getName() : "Other",
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));

        List<Budget> budgets = budgetRepository.findByUserId(userId);
        Map<String, BigDecimal> budgetMap = budgets.stream()
                .collect(Collectors.toMap(
                        b -> b.getCategory().getName(),
                        Budget::getMonthlyLimit));

        List<DashboardResponse.CategorySummary> categories = byCategory.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(e -> {
                    String catId = debits.stream()
                            .filter(t -> e.getKey().equals(t.getCategory() != null ? t.getCategory().getName() : "Other"))
                            .map(t -> t.getCategory() != null ? t.getCategory().getId().toString() : "")
                            .findFirst().orElse("");

                    double pct = total.compareTo(BigDecimal.ZERO) == 0 ? 0
                            : e.getValue().multiply(BigDecimal.valueOf(100))
                            .divide(total, 1, RoundingMode.HALF_UP).doubleValue();

                    BigDecimal limit = budgetMap.get(e.getKey());
                    String velocity = computeVelocity(e.getValue(), limit, month);

                    return new DashboardResponse.CategorySummary(catId, e.getKey(), e.getValue(), pct, limit, velocity);
                })
                .collect(Collectors.toList());

        return new DashboardResponse(month.toString(), total, categories);
    }

    private String computeVelocity(BigDecimal spent, BigDecimal limit, YearMonth month) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) == 0) return "ON_TRACK";

        int dayOfMonth = LocalDate.now().getDayOfMonth();
        int daysInMonth = month.lengthOfMonth();
        double dayFraction = (double) dayOfMonth / daysInMonth;
        BigDecimal expected = limit.multiply(BigDecimal.valueOf(dayFraction));

        if (spent.compareTo(limit) > 0) return "OVER_BUDGET";
        if (spent.compareTo(expected.multiply(BigDecimal.valueOf(1.2))) > 0) return "AT_RISK";
        return "ON_TRACK";
    }
}
