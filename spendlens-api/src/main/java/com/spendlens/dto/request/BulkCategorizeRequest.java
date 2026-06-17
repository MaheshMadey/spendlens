package com.spendlens.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record BulkCategorizeRequest(
    @NotEmpty List<UUID> transactionIds,
    @NotNull UUID categoryId
) {}
