package com.spendlens.dto.response;

import java.util.UUID;

public record ImportJobStatusResponse(
    UUID jobId,
    String status,
    Integer txTotal,
    Integer txImported,
    Integer txSkipped,
    String errorCode,
    String errorMessage
) {}
