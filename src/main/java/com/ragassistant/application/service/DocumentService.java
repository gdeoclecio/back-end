package com.ragassistant.application.service;

import com.ragassistant.application.dto.response.DocumentResponse;
import com.ragassistant.domain.entity.Document;
import com.ragassistant.domain.entity.DocumentStatus;
import com.ragassistant.domain.repository.ChunkRepository;
import com.ragassistant.domain.repository.DocumentRepository;
import com.ragassistant.exception.DocumentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ChunkRepository chunkRepository;

    @Transactional
    public DocumentResponse createDocument(String filename, String contentType, long size) {
        var document = Document.builder()
                .filename(filename)
                .contentType(contentType)
                .size(size)
                .status(DocumentStatus.PENDING)
                .build();

        document = documentRepository.save(document);
        return DocumentResponse.from(document);
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(UUID id) {
        var document = findDocumentOrThrow(id);
        return DocumentResponse.from(document);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> listDocuments() {
        return documentRepository.findAll().stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @Transactional
    public void deleteDocument(UUID id) {
        var document = findDocumentOrThrow(id);
        chunkRepository.deleteByDocumentId(id);
        documentRepository.delete(document);
    }

    @Transactional
    public void updateStatus(UUID id, DocumentStatus status) {
        var document = findDocumentOrThrow(id);
        document.setStatus(status);
        documentRepository.save(document);
    }

    @Transactional
    public void markAsFailed(UUID id, String errorMessage) {
        var document = findDocumentOrThrow(id);
        document.setStatus(DocumentStatus.FAILED);
        document.setErrorMessage(errorMessage);
        documentRepository.save(document);
    }

    Document findDocumentOrThrow(UUID id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException(id));
    }
}
