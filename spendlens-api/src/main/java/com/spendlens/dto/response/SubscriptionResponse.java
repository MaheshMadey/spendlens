package com.spendlens.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionResponse(
    UUID id,
    String merchantNormalized,
    BigDecimal amount,
    LocalDate lastChargeDate,
    LocalDate nextEstimatedDate,
    boolean isDismissed
) {}
