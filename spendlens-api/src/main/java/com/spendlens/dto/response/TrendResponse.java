package com.spendlens.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record TrendResponse(
    List<String> months,
    List<SeriesData> series
) {
    public record SeriesData(String categoryName, List<BigDecimal> amounts) {}
}
