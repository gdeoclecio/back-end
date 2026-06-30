package com.ragassistant.application.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record HealthResponse(
        String status,
        ApplicationHealth application,
        DatabaseHealth database,
        OpenAiHealth openai) {

    public record ApplicationHealth(String name, String version) {}

    public record DatabaseHealth(String status, String pgvector) {}

    public record OpenAiHealth(String status) {}
}
