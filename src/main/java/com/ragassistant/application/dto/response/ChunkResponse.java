package com.ragassistant.application.dto.response;

import com.ragassistant.domain.entity.Chunk;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ChunkResponse(
        UUID id,
        UUID documentId,
        String content,
        Integer chunkIndex,
        Integer tokenCount,
        Instant createdAt) {

    public static ChunkResponse from(Chunk chunk) {
        return ChunkResponse.builder()
                .id(chunk.getId())
                .documentId(chunk.getDocument().getId())
                .content(chunk.getContent())
                .chunkIndex(chunk.getChunkIndex())
                .tokenCount(chunk.getTokenCount())
                .createdAt(chunk.getCreatedAt())
                .build();
    }
}
