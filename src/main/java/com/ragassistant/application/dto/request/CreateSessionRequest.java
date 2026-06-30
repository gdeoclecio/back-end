package com.ragassistant.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateSessionRequest(@NotBlank(message = "O título da sessão é obrigatório") String title) {
}
