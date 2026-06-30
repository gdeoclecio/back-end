package com.ragassistant.controller.document;

import com.ragassistant.application.dto.response.ChunkResponse;
import com.ragassistant.application.dto.response.DocumentResponse;
import com.ragassistant.application.service.ChunkService;
import com.ragassistant.application.service.DocumentProcessingService;
import com.ragassistant.application.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final ChunkService chunkService;
    private final DocumentProcessingService documentProcessingService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> uploadDocument(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("O arquivo enviado está vazio");
        }

        var response = documentService.createDocument(
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize());

        documentProcessingService.processDocument(response.id(), file);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocument(@PathVariable UUID id) {
        var response = documentService.getDocumentById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> listDocuments() {
        var response = documentService.listDocuments();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{documentId}/chunks")
    public ResponseEntity<List<ChunkResponse>> listDocumentChunks(@PathVariable UUID documentId) {
        var response = chunkService.listChunksByDocument(documentId);
        return ResponseEntity.ok(response);
    }
}
