package com.spendlens.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateUserRuleRequest(
        @NotBlank String merchantPattern,
        @NotNull UUID categoryId
) {}
