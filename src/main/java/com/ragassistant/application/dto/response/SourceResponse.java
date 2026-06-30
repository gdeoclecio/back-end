package com.ragassistant.application.dto.response;

import com.ragassistant.domain.entity.Source;
import lombok.Builder;

import java.util.UUID;

@Builder
public record SourceResponse(
        UUID chunkId,
        UUID documentId,
        String documentName,
        String content,
        Double relevanceScore,
        Integer pageNumber) {

    public static SourceResponse from(Source source) {
        return SourceResponse.builder()
                .chunkId(source.getChunkId())
                .documentId(source.getDocumentId())
                .documentName(source.getDocumentName())
                .content(source.getContent())
                .relevanceScore(source.getRelevanceScore())
                .pageNumber(source.getPageNumber())
                .build();
    }
}
