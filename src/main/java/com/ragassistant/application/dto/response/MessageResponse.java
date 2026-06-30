package com.ragassistant.application.dto.response;

import com.ragassistant.domain.entity.Message;
import com.ragassistant.domain.entity.MessageRole;
import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record MessageResponse(
        UUID id,
        UUID sessionId,
        MessageRole role,
        String content,
        List<SourceResponse> sources,
        Instant createdAt) {

    public static MessageResponse from(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .sessionId(message.getSession().getId())
                .role(message.getRole())
                .content(message.getContent())
                .sources(message.getSources() != null
                        ? message.getSources().stream().map(SourceResponse::from).toList()
                        : List.of())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
