package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record Provider(
        UUID id,
        String name,
        int priority,
        boolean enabled,
        String healthStatus,
        String configurationKey,
        Instant createdAt) {
}
