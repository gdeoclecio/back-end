package com.ragassistant.controller.message;

import com.ragassistant.application.dto.request.SendMessageRequest;
import com.ragassistant.application.dto.response.MessageResponse;
import com.ragassistant.application.service.MessageService;
import com.ragassistant.domain.entity.MessageRole;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/sessions/{sessionId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable UUID sessionId,
            @RequestBody @Valid SendMessageRequest request) {
        var response = messageService.addMessageToSession(sessionId, MessageRole.USER, request.content());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<MessageResponse>> listMessages(@PathVariable UUID sessionId) {
        var response = messageService.listMessagesBySession(sessionId);
        return ResponseEntity.ok(response);
    }
}
