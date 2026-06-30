package com.ragassistant.application.dto.response;

import com.ragassistant.domain.entity.Session;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record SessionResponse(
        UUID id,
        String title,
        Instant createdAt,
        Instant updatedAt) {

    public static SessionResponse from(Session session) {
        return SessionResponse.builder()
                .id(session.getId())
                .title(session.getTitle())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }
}
