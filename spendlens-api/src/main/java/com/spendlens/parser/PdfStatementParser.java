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
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Order(2)
public class PdfStatementParser implements StatementParser {

    private static final Pattern TX_PATTERN = Pattern.compile(
            "(\\d{2}[/\\-]\\d{2}[/\\-]\\d{2,4})\\s+(.+?)\\s+(\\d[\\d,]*\\.\\d{2})\\s+(\\d[\\d,]*\\.\\d{2})",
            Pattern.MULTILINE);

    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yy")
    );

    @Override
    public boolean supports(String filename, String contentType) {
        return filename != null && filename.toLowerCase().endsWith(".pdf");
    }

    @Override
    public ParseResult parse(InputStream inputStream, String filename) throws Exception {
        String text;
        try (PDDocument doc = Loader.loadPDF(inputStream.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            text = stripper.getText(doc);
        }

        String bankName = detectBank(text);
        List<ParsedTransaction> transactions = new ArrayList<>();
        LocalDate minDate = null, maxDate = null;

        Matcher m = TX_PATTERN.matcher(text);
        while (m.find()) {
            LocalDate date = parseDate(m.group(1));
            if (date == null) continue;

            String description = m.group(2).trim();
            BigDecimal amount = new BigDecimal(m.group(3).replace(",", ""));
            String txType = description.toLowerCase().contains("cr") ? "CREDIT" : "DEBIT";

            transactions.add(new ParsedTransaction(date, description, amount, txType));
            if (minDate == null || date.isBefore(minDate)) minDate = date;
            if (maxDate == null || date.isAfter(maxDate)) maxDate = date;
        }

        if (transactions.isEmpty()) throw new ParseException("No transactions found in PDF");
        return new ParseResult(bankName, minDate, maxDate, transactions);
    }

    private String detectBank(String text) {
        String upper = text.toUpperCase();
        if (upper.contains("HDFC BANK")) return "HDFC";
        if (upper.contains("ICICI BANK")) return "ICICI";
        if (upper.contains("STATE BANK OF INDIA") || upper.contains("SBI")) return "SBI";
        if (upper.contains("AXIS BANK")) return "AXIS";
        if (upper.contains("KOTAK MAHINDRA")) return "KOTAK";
        return "UNKNOWN";
    }

    private LocalDate parseDate(String raw) {
        for (DateTimeFormatter fmt : DATE_FORMATS) {
            try {
                return LocalDate.parse(raw, fmt);
            } catch (Exception ignored) {}
        }
        return null;
    }
}
