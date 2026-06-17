package com.spendlens.service;

import com.spendlens.domain.Transaction;
import com.spendlens.dto.response.TrendResponse;
import com.spendlens.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TrendService {

    private final TransactionRepository transactionRepository;

    public TrendService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public TrendResponse getTrends(UUID userId, int months) {
        YearMonth current = YearMonth.now();
        List<YearMonth> monthRange = new ArrayList<>();
        for (int i = months - 1; i >= 0; i--) {
            monthRange.add(current.minusMonths(i));
        }

        LocalDate start = monthRange.get(0).atDay(1);
        LocalDate end = monthRange.get(monthRange.size() - 1).atEndOfMonth();

        List<Transaction> transactions = transactionRepository
                .findByUserIdAndTxDateBetween(userId, start, end)
                .stream()
                .filter(t -> "DEBIT".equals(t.getTxType()))
                .toList();

        Map<String, Map<YearMonth, BigDecimal>> categoryMonthAmounts = new LinkedHashMap<>();

        for (Transaction tx : transactions) {
            String catName = tx.getCategory() != null ? tx.getCategory().getName() : "Other";
            YearMonth ym = YearMonth.from(tx.getTxDate());
            categoryMonthAmounts
                    .computeIfAbsent(catName, k -> new HashMap<>())
                    .merge(ym, tx.getAmount(), BigDecimal::add);
        }

        List<String> monthLabels = monthRange.stream()
                .map(m -> m.format(DateTimeFormatter.ofPattern("MMM yyyy")))
                .collect(Collectors.toList());

        List<TrendResponse.SeriesData> series = categoryMonthAmounts.entrySet().stream()
                .sorted(Map.Entry.<String, Map<YearMonth, BigDecimal>>comparingByValue(
                        Comparator.comparingDouble(m -> -m.values().stream()
                                .mapToDouble(BigDecimal::doubleValue).sum())))
                .limit(10)
                .map(e -> {
                    List<BigDecimal> amounts = monthRange.stream()
                            .map(m -> e.getValue().getOrDefault(m, BigDecimal.ZERO))
                            .collect(Collectors.toList());
                    return new TrendResponse.SeriesData(e.getKey(), amounts);
                })
                .collect(Collectors.toList());

        return new TrendResponse(monthLabels, series);
    }
}
