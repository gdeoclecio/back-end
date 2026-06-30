package com.ragassistant.infrastructure.parser;

import java.io.InputStream;

@FunctionalInterface
public interface DocumentParser {

    String parse(InputStream inputStream);
}
