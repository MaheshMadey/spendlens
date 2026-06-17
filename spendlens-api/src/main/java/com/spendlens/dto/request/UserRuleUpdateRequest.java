package com.spendlens.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UserRuleUpdateRequest(@NotNull UUID categoryId) {}
