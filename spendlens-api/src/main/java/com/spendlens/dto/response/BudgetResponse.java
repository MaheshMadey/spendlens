package com.spendlens.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BudgetResponse(
    UUID id,
    UUID categoryId,
    String categoryName,
    BigDecimal monthlyLimit,
    Instant createdAt,
    Instant updatedAt
) {}
