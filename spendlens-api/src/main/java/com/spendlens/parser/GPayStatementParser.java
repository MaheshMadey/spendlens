package com.spendlens.parser;

import com.spendlens.exception.ParseException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Parses Google Pay transaction statement PDFs.
 * PDFBox extracts each transaction as 6 consecutive lines:
 *   01 May, 2026
 *   03:08 PM
 *   Paid to Amazon Pay on Delivery   (or "Received from Name")
 *   UPI Transaction ID: 122431500979
 *   Paid by HDFC Bank 7868           (or "Paid to HDFC Bank..." for credits)
 *   ₹3,866
 */
@Component
@Order(1)
public class GPayStatementParser implements StatementParser {

    // "01 May, 2026"
    private static final Pattern DATE_LINE = Pattern.compile(
            "^(\\d{1,2}) (Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec), (\\d{4})$",
            Pattern.CASE_INSENSITIVE);

    // "03:08 PM"  (use \s+ so non-breaking spaces don't trip it)
    private static final Pattern TIME_LINE = Pattern.compile(
            "^\\d{1,2}:\\d{2}\\s*[AP]M$",
            Pattern.CASE_INSENSITIVE);

    // "UPI Transaction ID: 122431500979"
    private static final Pattern UPI_ID_LINE = Pattern.compile(
            "^UPI\\s+Transaction\\s+ID:\\s*",
            Pattern.CASE_INSENSITIVE);

    // "₹3,866" or "₹224.19"
    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
            "[₹₨]([\\d,]+(?:\\.\\d{1,2})?)");

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("d MMM, yyyy", Locale.ENGLISH);

    // Header line present in every GPay PDF — used for content-sniff in supports()
    private static final String GPAY_HEADER_MARKER = "Transaction statement";

    @Override
    public boolean supports(String filename, String contentType) {
        if (filename == null) return false;
        String lower = filename.toLowerCase();
        return lower.contains("gpay")
                || lower.contains("google_pay")
                || lower.contains("google pay")
                || lower.contains("transaction statement");
    }

    /** Secondary check: does the PDF text look like a GPay statement? */
    public boolean looksLikeGPay(String pdfText) {
        return pdfText != null && pdfText.contains(GPAY_HEADER_MARKER)
                && pdfText.contains("UPI Transaction ID:");
    }

    @Override
    public ParseResult parse(InputStream inputStream, String filename) throws Exception {
        String text;
        try (PDDocument doc = Loader.loadPDF(inputStream.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            text = stripper.getText(doc);
        }

        List<String> lines = text.lines()
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());

        List<ParsedTransaction> transactions = new ArrayList<>();
        LocalDate minDate = null, maxDate = null;

        int i = 0;
        while (i < lines.size()) {
            Matcher dateMatcher = DATE_LINE.matcher(lines.get(i));
            if (!dateMatcher.matches()) {
                i++;
                continue;
            }

            LocalDate date = parseDate(lines.get(i));
            if (date == null || i + 5 >= lines.size()) {
                i++;
                continue;
            }

            if (!TIME_LINE.matcher(lines.get(i + 1)).matches()) {
                i++;
                continue;
            }

            String descLine = lines.get(i + 2);
            String upiLine  = lines.get(i + 3);
            // lines.get(i + 4) = bank info line, skipped
            String amtLine  = lines.get(i + 5);

            if (!UPI_ID_LINE.matcher(upiLine).find()) {
                i++;
                continue;
            }

            BigDecimal amount = parseAmount(amtLine);
            if (amount == null) {
                i++;
                continue;
            }

            String descLower = descLine.toLowerCase();
            boolean isCredit = descLower.startsWith("received from");
            String txType = isCredit ? "CREDIT" : "DEBIT";

            String description;
            if (descLower.startsWith("paid to ")) {
                description = descLine.substring("paid to ".length()).trim();
            } else if (descLower.startsWith("received from ")) {
                description = descLine.substring("received from ".length()).trim();
            } else {
                description = descLine;
            }

            transactions.add(new ParsedTransaction(date, description, amount, txType));
            if (minDate == null || date.isBefore(minDate)) minDate = date;
            if (maxDate == null || date.isAfter(maxDate)) maxDate = date;
            i += 6;
        }

        if (transactions.isEmpty()) {
            throw new ParseException("No transactions found in Google Pay PDF");
        }
        return new ParseResult("Google Pay", minDate, maxDate, transactions);
    }

    private LocalDate parseDate(String line) {
        try {
            return LocalDate.parse(line, DATE_FMT);
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseAmount(String line) {
        Matcher m = AMOUNT_PATTERN.matcher(line);
        if (m.find()) {
            try {
                return new BigDecimal(m.group(1).replace(",", ""));
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }
}
