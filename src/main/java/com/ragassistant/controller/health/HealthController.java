package com.ragassistant.controller.health;

import com.ragassistant.application.dto.response.HealthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;

@RestController
@RequiredArgsConstructor
public class HealthController {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    @Value("${spring.application.name:rag-assistant-api}")
    private String appName;

    @Value("${spring.ai.openai.api-key:}")
    private String openAiApiKey;

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        var appHealth = checkApplication();
        var dbHealth = checkDatabase();
        var aiHealth = checkOpenAi();

        var overallStatus = "DOWN";
        if ("UP".equals(dbHealth.status())) {
            overallStatus = "UP";
        }

        var response = new HealthResponse(overallStatus, appHealth, dbHealth, aiHealth);
        return ResponseEntity.ok(response);
    }

    private HealthResponse.ApplicationHealth checkApplication() {
        return new HealthResponse.ApplicationHealth(appName, "0.0.1-SNAPSHOT");
    }

    private HealthResponse.DatabaseHealth checkDatabase() {
        try (Connection conn = dataSource.getConnection()) {
            if (!conn.isValid(3)) {
                return new HealthResponse.DatabaseHealth("DOWN", "DOWN");
            }

            var pgvectorStatus = "DOWN";
            try {
                var result = jdbcTemplate.queryForObject(
                        "SELECT 1 FROM pg_extension WHERE extname = 'vector'", Integer.class);
                pgvectorStatus = (result != null && result == 1) ? "UP" : "DOWN";
            } catch (Exception e) {
                pgvectorStatus = "DOWN";
            }

            return new HealthResponse.DatabaseHealth("UP", pgvectorStatus);
        } catch (Exception e) {
            return new HealthResponse.DatabaseHealth("DOWN", "DOWN");
        }
    }

    private HealthResponse.OpenAiHealth checkOpenAi() {
        var status = (openAiApiKey != null && !openAiApiKey.isBlank()) ? "CONFIGURED" : "MISSING";
        return new HealthResponse.OpenAiHealth(status);
    }
}
