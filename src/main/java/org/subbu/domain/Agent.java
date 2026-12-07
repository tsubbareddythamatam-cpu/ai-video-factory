package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record Agent(
        UUID id,
        String name,
        String agentType,
        boolean enabled,
        String healthStatus,
        Instant lastHeartbeat) {
}
