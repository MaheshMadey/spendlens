package com.spendlens.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
    UUID id,
    LocalDate txDate,
    BigDecimal amount,
    String txType,
    String description,
    String merchantNormalized,
    UUID categoryId,
    String categoryName,
    boolean isManualOverride,
    Instant createdAt
) {}
