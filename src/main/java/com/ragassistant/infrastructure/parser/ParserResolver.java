package com.ragassistant.infrastructure.parser;

import com.ragassistant.exception.DocumentParsingException;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ParserResolver {

    private final Map<String, DocumentParser> parsers;

    public ParserResolver(
            PdfDocumentParser pdfParser,
            DocxDocumentParser docxParser,
            TxtDocumentParser txtParser) {
        parsers = Map.of(
                "application/pdf", pdfParser,
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", docxParser,
                "text/plain", txtParser
        );
    }

    public DocumentParser resolve(String contentType) {
        var parser = parsers.get(contentType);
        if (parser == null) {
            throw new DocumentParsingException("Tipo de arquivo não suportado: " + contentType, null);
        }
        return parser;
    }
}
