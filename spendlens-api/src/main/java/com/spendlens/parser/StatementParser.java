package com.spendlens.parser;

import java.io.InputStream;

public interface StatementParser {
    ParseResult parse(InputStream inputStream, String filename) throws Exception;
    boolean supports(String filename, String contentType);
}
