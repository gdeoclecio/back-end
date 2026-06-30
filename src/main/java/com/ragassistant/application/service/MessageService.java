package com.ragassistant.application.service;

import com.ragassistant.application.dto.response.MessageResponse;
import com.ragassistant.domain.entity.Message;
import com.ragassistant.domain.entity.MessageRole;
import com.ragassistant.domain.entity.Source;
import com.ragassistant.domain.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final SessionService sessionService;

    @Transactional
    public MessageResponse addMessageToSession(UUID sessionId, MessageRole role, String content) {
        return addMessageToSession(sessionId, role, content, null);
    }

    @Transactional
    public MessageResponse addMessageToSession(UUID sessionId, MessageRole role, String content, List<Source> sources) {
        var session = sessionService.findSessionOrThrow(sessionId);

        var message = Message.builder()
                .session(session)
                .role(role)
                .content(content)
                .sources(sources)
                .build();

        message = messageRepository.save(message);
        return MessageResponse.from(message);
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> listMessagesBySession(UUID sessionId) {
        sessionService.findSessionOrThrow(sessionId);

        return messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId).stream()
                .map(MessageResponse::from)
                .toList();
    }
}
