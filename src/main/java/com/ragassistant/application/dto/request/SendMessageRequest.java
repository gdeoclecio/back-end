package com.ragassistant.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SendMessageRequest(@NotBlank(message = "O conteúdo da mensagem é obrigatório") String content) {
}
