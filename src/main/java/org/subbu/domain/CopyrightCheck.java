package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record CopyrightCheck(
        UUID id,
        UUID videoProjectId,
        String status,
        String evidence,
        String checkedBy,
        Instant checkedAt) {
}
