package com.spendlens.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
    String month,
    BigDecimal totalSpend,
    List<CategorySummary> categories
) {
    public record CategorySummary(
        String categoryId,
        String categoryName,
        BigDecimal amount,
        double percentage,
        BigDecimal budgetLimit,
        String velocity
    ) {}
}
