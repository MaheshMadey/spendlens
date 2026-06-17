package com.spendlens.dto.response;

import java.util.UUID;

public record UploadResponse(UUID jobId, UUID statementId) {}
