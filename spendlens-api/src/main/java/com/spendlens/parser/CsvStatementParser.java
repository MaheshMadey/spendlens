package com.spendlens.parser;

import com.opencsv.CSVReader;
import com.spendlens.exception.ParseException;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvStatementParser implements StatementParser {

    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy")
    );

    @Override
    public boolean supports(String filename, String contentType) {
        return filename != null && filename.toLowerCase().endsWith(".csv");
    }

    @Override
    public ParseResult parse(java.io.InputStream inputStream, String filename) throws Exception {
        List<ParsedTransaction> transactions = new ArrayList<>();
        LocalDate minDate = null, maxDate = null;

        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream))) {
            String[] header = reader.readNext();
            if (header == null) throw new ParseException("CSV file is empty");

            int dateCol = findCol(header, "date", "value date", "transaction date");
            int descCol = findCol(header, "description", "narration", "particulars", "remarks");
            int debitCol = findCol(header, "debit", "withdrawal", "dr");
            int creditCol = findCol(header, "credit", "deposit", "cr");
            int amountCol = findCol(header, "amount");

            String[] row;
            while ((row = reader.readNext()) != null) {
                if (row.length == 0 || allBlank(row)) continue;

                LocalDate date = parseDate(row[dateCol].trim());
                if (date == null) continue;

                String description = row[descCol].trim();
                BigDecimal amount;
                String txType;

                if (amountCol >= 0) {
                    String raw = row[amountCol].trim().replaceAll("[,₹$]", "");
                    if (raw.isBlank()) continue;
                    amount = new BigDecimal(raw).abs();
                    txType = amount.compareTo(BigDecimal.ZERO) < 0 ? "DEBIT" : "CREDIT";
                    amount = amount.abs();
                } else {
                    String debitRaw = debitCol >= 0 ? row[debitCol].trim().replaceAll("[,₹$]", "") : "";
                    String creditRaw = creditCol >= 0 ? row[creditCol].trim().replaceAll("[,₹$]", "") : "";

                    if (!debitRaw.isBlank() && !debitRaw.equals("0")) {
                        amount = new BigDecimal(debitRaw);
                        txType = "DEBIT";
                    } else if (!creditRaw.isBlank() && !creditRaw.equals("0")) {
                        amount = new BigDecimal(creditRaw);
                        txType = "CREDIT";
                    } else {
                        continue;
                    }
                }

                transactions.add(new ParsedTransaction(date, description, amount, txType));
                if (minDate == null || date.isBefore(minDate)) minDate = date;
                if (maxDate == null || date.isAfter(maxDate)) maxDate = date;
            }
        }

        if (transactions.isEmpty()) throw new ParseException("No transactions found in CSV");
        return new ParseResult("UNKNOWN", minDate, maxDate, transactions);
    }

    private int findCol(String[] header, String... names) {
        // Exact match first
        for (String name : names) {
            for (int i = 0; i < header.length; i++) {
                if (header[i].trim().toLowerCase().equals(name)) return i;
            }
        }
        // Substring match only for names longer than 2 chars (avoids "cr" matching "description")
        for (String name : names) {
            if (name.length() <= 2) continue;
            for (int i = 0; i < header.length; i++) {
                if (header[i].trim().toLowerCase().contains(name)) return i;
            }
        }
        return -1;
    }

    private LocalDate parseDate(String raw) {
        String cleaned = raw.replaceAll("[^\\d/\\-]", "");
        for (DateTimeFormatter fmt : DATE_FORMATS) {
            try {
                return LocalDate.parse(cleaned, fmt);
            } catch (DateTimeParseException ignored) {}
        }
        return null;
    }

    private boolean allBlank(String[] row) {
        for (String s : row) if (!s.isBlank()) return false;
        return true;
    }
}
