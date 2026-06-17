package com.spendlens.service;

import com.spendlens.domain.Subscription;
import com.spendlens.domain.Transaction;
import com.spendlens.repository.SubscriptionRepository;
import com.spendlens.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SubscriptionDetectionService {

    private final TransactionRepository transactionRepository;
    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionDetectionService(TransactionRepository transactionRepository,
                                         SubscriptionRepository subscriptionRepository) {
        this.transactionRepository = transactionRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional
    public void detect(UUID userId) {
        LocalDate windowStart = LocalDate.now().minusMonths(6);
        List<Transaction> debits = transactionRepository.findByUserIdAndTxDateBetween(
                userId, windowStart, LocalDate.now());

        Map<String, List<Transaction>> byMerchant = debits.stream()
                .filter(t -> "DEBIT".equals(t.getTxType()))
                .collect(Collectors.groupingBy(Transaction::getMerchantNormalized));

        for (Map.Entry<String, List<Transaction>> entry : byMerchant.entrySet()) {
            String merchant = entry.getKey();
            List<Transaction> txList = entry.getValue();
            if (txList.size() < 2) continue;

            txList.sort((a, b) -> a.getTxDate().compareTo(b.getTxDate()));
            if (!isRecurring(txList)) continue;

            BigDecimal avgAmount = txList.stream()
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(txList.size()), 2, java.math.RoundingMode.HALF_UP);

            Transaction latest = txList.get(txList.size() - 1);
            LocalDate nextDate = estimateNext(txList);

            subscriptionRepository.findByUserIdAndMerchantNormalized(userId, merchant)
                    .ifPresentOrElse(
                            sub -> {
                                sub.setAmount(avgAmount);
                                sub.setLastChargeDate(latest.getTxDate());
                                sub.setNextEstimatedDate(nextDate);
                                subscriptionRepository.save(sub);
                            },
                            () -> {
                                Subscription sub = new Subscription();
                                sub.setUser(latest.getUser());
                                sub.setMerchantNormalized(merchant);
                                sub.setAmount(avgAmount);
                                sub.setLastChargeDate(latest.getTxDate());
                                sub.setNextEstimatedDate(nextDate);
                                sub.setNewAlertShown(false);
                                subscriptionRepository.save(sub);
                            });
        }
    }

    private boolean isRecurring(List<Transaction> sorted) {
        if (sorted.size() < 2) return false;
        List<Long> gaps = new java.util.ArrayList<>();
        for (int i = 1; i < sorted.size(); i++) {
            gaps.add(ChronoUnit.DAYS.between(sorted.get(i - 1).getTxDate(), sorted.get(i).getTxDate()));
        }
        double avg = gaps.stream().mapToLong(Long::longValue).average().orElse(0);
        return avg >= 25 && avg <= 35;
    }

    private LocalDate estimateNext(List<Transaction> sorted) {
        List<Long> gaps = new java.util.ArrayList<>();
        for (int i = 1; i < sorted.size(); i++) {
            gaps.add(ChronoUnit.DAYS.between(sorted.get(i - 1).getTxDate(), sorted.get(i).getTxDate()));
        }
        long avgGap = Math.round(gaps.stream().mapToLong(Long::longValue).average().orElse(30));
        return sorted.get(sorted.size() - 1).getTxDate().plusDays(avgGap);
    }
}
