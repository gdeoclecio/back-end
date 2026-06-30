package com.ragassistant.infrastructure.parser;

import com.ragassistant.exception.DocumentParsingException;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class DocxDocumentParser implements DocumentParser {

    @Override
    public String parse(InputStream inputStream) {
        try (var document = new XWPFDocument(inputStream)) {
            var paragraphs = document.getParagraphs();
            var text = new StringBuilder();
            for (var paragraph : paragraphs) {
                text.append(paragraph.getText()).append("\n");
            }
            return text.toString().strip();
        } catch (IOException e) {
            throw new DocumentParsingException("Erro ao ler o arquivo DOCX", e);
        } catch (Exception e) {
            throw new DocumentParsingException("Erro ao extrair texto do DOCX", e);
        }
    }
}
