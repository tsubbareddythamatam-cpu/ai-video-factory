package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record VideoProject(
        UUID id,
        UUID workflowId,
        String title,
        String status,
        String metadataJson,
        Instant createdAt,
        Instant updatedAt) {
}
