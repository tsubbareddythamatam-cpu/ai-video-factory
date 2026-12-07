package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record Analytics(
        UUID id,
        UUID videoProjectId,
        UUID uploadHistoryId,
        Instant recordedAt,
        long impressions,
        double clickThroughRate,
        long averageViewDurationMillis,
        long watchTimeMillis,
        long subscribersGained,
        long engagementCount) {
}
