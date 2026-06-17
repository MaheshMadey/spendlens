package com.spendlens.parser;

import java.time.LocalDate;
import java.util.List;

public record ParseResult(
        String bankName,
        LocalDate periodStart,
        LocalDate periodEnd,
        List<ParsedTransaction> transactions
) {}
