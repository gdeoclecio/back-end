package com.ragassistant.infrastructure.parser;

import com.ragassistant.exception.DocumentParsingException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class PdfDocumentParser implements DocumentParser {

    @Override
    public String parse(InputStream inputStream) {
        try {
            var bytes = inputStream.readAllBytes();
            try (var document = Loader.loadPDF(bytes)) {
                if (document.isEncrypted()) {
                    throw new DocumentParsingException("PDF criptografado não é suportado", null);
                }
                var stripper = new PDFTextStripper();
                var text = stripper.getText(document);
                return text != null ? text.strip() : "";
            }
        } catch (DocumentParsingException e) {
            throw e;
        } catch (IOException e) {
            throw new DocumentParsingException("Erro ao ler o arquivo PDF", e);
        } catch (Exception e) {
            throw new DocumentParsingException("Erro ao extrair texto do PDF", e);
        }
    }
}
