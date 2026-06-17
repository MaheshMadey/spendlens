package com.spendlens.dto.response;

import java.time.Instant;
import java.util.UUID;

public record UserRuleResponse(
    UUID id,
    String merchantPattern,
    UUID categoryId,
    String categoryName,
    Instant createdAt
) {}
