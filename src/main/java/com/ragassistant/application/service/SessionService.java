package com.ragassistant.application.service;

import com.ragassistant.application.dto.response.SessionResponse;
import com.ragassistant.domain.entity.Session;
import com.ragassistant.domain.repository.SessionRepository;
import com.ragassistant.exception.SessionNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;

    @Transactional
    public SessionResponse createSession(String title) {
        var session = Session.builder()
                .title(title)
                .build();

        session = sessionRepository.save(session);
        return SessionResponse.from(session);
    }

    @Transactional(readOnly = true)
    public SessionResponse getSessionById(UUID id) {
        var session = findSessionOrThrow(id);
        return SessionResponse.from(session);
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> listSessions() {
        return sessionRepository.findAll().stream()
                .map(SessionResponse::from)
                .toList();
    }

    @Transactional
    public void deleteSession(UUID id) {
        var session = findSessionOrThrow(id);
        sessionRepository.delete(session);
    }

    Session findSessionOrThrow(UUID id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new SessionNotFoundException(id));
    }
}
