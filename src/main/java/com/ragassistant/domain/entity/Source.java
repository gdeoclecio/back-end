package com.ragassistant.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Source {
    private UUID chunkId;
    private UUID documentId;
    private String documentName;
    private String content;
    private Double relevanceScore;
    private Integer pageNumber;
}
