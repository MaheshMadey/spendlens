package com.spendlens.parser;

import com.spendlens.exception.ParseException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StatementParserFactory {

    private final List<StatementParser> parsers;
    private final GPayStatementParser gPayParser;

    public StatementParserFactory(List<StatementParser> parsers, GPayStatementParser gPayParser) {
        this.parsers = parsers;
        this.gPayParser = gPayParser;
    }

    public StatementParser getParser(String filename, String contentType) {
        return parsers.stream()
                .filter(p -> p.supports(filename, contentType))
                .findFirst()
                .orElseThrow(() -> new ParseException(
                        "Unsupported file type: " + filename + ". Only PDF and CSV are supported."));
    }

    /**
     * Returns the GPay parser for content-based fallback when filename matching fails.
     */
    public GPayStatementParser getGPayParser() {
        return gPayParser;
    }
}
