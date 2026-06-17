package com.spendlens.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class MerchantNormalizer {

    private static final Pattern UPI_SUFFIX = Pattern.compile(
            "\\s*(UPI|NEFT|IMPS|REF|TXN|NACH|ACH|RTGS)\\s*[\\w/\\-]*$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern NUMERIC_SUFFIX = Pattern.compile("\\s+\\d{4,}$");

    public String normalize(String rawDescription) {
        if (rawDescription == null || rawDescription.isBlank()) return "OTHER";

        String result = rawDescription.trim().toUpperCase();
        result = UPI_SUFFIX.matcher(result).replaceAll("").trim();
        result = NUMERIC_SUFFIX.matcher(result).replaceAll("").trim();

        if (result.isBlank()) return "OTHER";
        return result.length() > 255 ? result.substring(0, 255) : result;
    }
}
