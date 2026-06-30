package com.ragassistant.infrastructure.parser;

import com.ragassistant.exception.DocumentParsingException;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class TxtDocumentParser implements DocumentParser {

    @Override
    public String parse(InputStream inputStream) {
        try (var reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            var text = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append("\n");
            }
            return text.toString().strip();
        } catch (IOException e) {
            throw new DocumentParsingException("Erro ao ler o arquivo TXT", e);
        } catch (Exception e) {
            throw new DocumentParsingException("Erro ao extrair texto do TXT", e);
        }
    }
}
