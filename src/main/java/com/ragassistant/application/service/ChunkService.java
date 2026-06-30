package com.ragassistant.application.service;

import com.ragassistant.application.dto.response.ChunkResponse;
import com.ragassistant.application.port.outbound.ChunkPostProcessor;
import com.ragassistant.domain.entity.Chunk;
import com.ragassistant.domain.entity.Document;
import com.ragassistant.domain.entity.DocumentStatus;
import com.ragassistant.domain.repository.ChunkRepository;
import com.ragassistant.domain.repository.DocumentRepository;
import com.ragassistant.exception.DocumentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChunkService {

    private final ChunkRepository chunkRepository;
    private final DocumentRepository documentRepository;
    private final List<ChunkPostProcessor> postProcessors;

    @Transactional
    public List<ChunkResponse> createChunksFromDocument(UUID documentId, String rawText, int chunkSize, int overlap) {
        var document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        document.setStatus(DocumentStatus.CHUNKING);
        documentRepository.save(document);

        var chunks = splitText(rawText, chunkSize, overlap);
        var chunkEntities = new ArrayList<Chunk>();

        for (int i = 0; i < chunks.size(); i++) {
            var chunk = Chunk.builder()
                    .document(document)
                    .content(chunks.get(i))
                    .chunkIndex(i)
                    .tokenCount(estimateTokenCount(chunks.get(i)))
                    .build();
            chunkEntities.add(chunk);
        }

        var saved = chunkRepository.saveAll(chunkEntities);

        document.setStatus(DocumentStatus.EMBEDDING);
        documentRepository.save(document);

        saved.forEach(chunk -> postProcessors.forEach(processor -> processor.process(chunk)));

        return saved.stream()
                .map(ChunkResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChunkResponse> listChunksByDocument(UUID documentId) {
        return chunkRepository.findByDocumentId(documentId).stream()
                .map(ChunkResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Chunk> findChunksByDocumentId(UUID documentId) {
        return chunkRepository.findByDocumentId(documentId);
    }

    private List<String> splitText(String text, int chunkSize, int overlap) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        var result = new ArrayList<String>();
        int start = 0;
        int length = text.length();

        while (start < length) {
            int end = Math.min(start + chunkSize, length);
            if (end < length) {
                end = findBreakBoundary(text, end);
            }
            result.add(text.substring(start, end).trim());
            start = end - overlap;
            if (start >= length) {
                break;
            }
        }

        return result;
    }

    private int findBreakBoundary(String text, int position) {
        var breakChars = new char[]{'.', '!', '?', '\n', ' ', ','};
        int searchStart = Math.max(position - 50, 0);
        for (int i = position - 1; i >= searchStart; i--) {
            for (var breakChar : breakChars) {
                if (text.charAt(i) == breakChar) {
                    return i + 1;
                }
            }
        }
        return position;
    }

    private int estimateTokenCount(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }
}
