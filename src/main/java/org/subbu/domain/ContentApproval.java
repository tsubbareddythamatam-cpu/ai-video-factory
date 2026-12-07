package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record ContentApproval(
        UUID id,
        UUID videoProjectId,
        String status,
        String requestedBy,
        Instant requestedAt,
        String decidedBy,
        Instant decidedAt,
        String decisionNotes) {
}
