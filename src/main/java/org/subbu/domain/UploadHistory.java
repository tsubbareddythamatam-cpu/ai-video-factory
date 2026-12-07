package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record UploadHistory(
        UUID id,
        UUID videoProjectId,
        String platform,
        String remoteId,
        String url,
        String status,
        Instant scheduledAt,
        Instant publishedAt,
        String errorMessage,
        Instant createdAt) {
}
