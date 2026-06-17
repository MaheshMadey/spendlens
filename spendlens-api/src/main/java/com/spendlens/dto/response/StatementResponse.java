package com.spendlens.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record StatementResponse(
    UUID id,
    String filename,
    String bankName,
    String fileType,
    LocalDate periodStart,
    LocalDate periodEnd,
    Instant uploadedAt
) {}
