package com.ragassistant.application.service;

import com.ragassistant.domain.entity.DocumentStatus;
import com.ragassistant.exception.DocumentParsingException;
import com.ragassistant.infrastructure.file.FileStorageService;
import com.ragassistant.infrastructure.parser.ParserResolver;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(DocumentProcessingService.class);

    private final DocumentService documentService;
    private final ChunkService chunkService;
    private final FileStorageService fileStorageService;
    private final ParserResolver parserResolver;

    @Async("documentProcessingExecutor")
    public void processDocument(UUID documentId, MultipartFile file) {
        try {
            documentService.updateStatus(documentId, DocumentStatus.PARSING);

            var storedFilename = fileStorageService.store(file.getInputStream(), file.getOriginalFilename());

            var parser = parserResolver.resolve(file.getContentType());
            String rawText;
            try (var inputStream = fileStorageService.read(storedFilename)) {
                rawText = parser.parse(inputStream);
            }

            chunkService.createChunksFromDocument(documentId, rawText, 1000, 200);

            documentService.updateStatus(documentId, DocumentStatus.DONE);

            log.info("Documento {} processado com sucesso", documentId);
        } catch (DocumentParsingException e) {
            log.error("Erro de parsing no documento {}: {}", documentId, e.getMessage());
            documentService.markAsFailed(documentId, e.getMessage());
        } catch (IOException e) {
            log.error("Erro de I/O no documento {}: {}", documentId, e.getMessage());
            documentService.markAsFailed(documentId, "Erro de I/O: " + e.getMessage());
        } catch (Exception e) {
            log.error("Erro inesperado ao processar documento {}: {}", documentId, e.getMessage(), e);
            documentService.markAsFailed(documentId, "Erro inesperado: " + e.getMessage());
        }
    }
}
