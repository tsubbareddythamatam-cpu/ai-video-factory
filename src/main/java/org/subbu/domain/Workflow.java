package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record Workflow(
        UUID id,
        UUID userId,
        String topic,
        String status,
        String currentStage,
        String checkpointJson,
        Instant createdAt,
        Instant updatedAt) {
}
